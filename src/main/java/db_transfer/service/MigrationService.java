package db_transfer.service;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.sql.DataSource;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import db_transfer.model.DbConnection;
import db_transfer.model.MigrationLog;
import db_transfer.model.MigrationRequest;
import db_transfer.repository.DbConnectionRepository;
import db_transfer.repository.MigrationLogRepository;
import db_transfer.util.DataSourceFactory;

@Service
@Transactional
public class MigrationService {

    private final MigrationLogRepository logRepository;
    private final DbConnectionRepository connectionRepository;
    private final LiveLogService liveLogService;
    private final SimpMessagingTemplate messagingTemplate;

    private final Set<String> runningJobs = ConcurrentHashMap.newKeySet();

    public MigrationService(MigrationLogRepository logRepository,
                            DbConnectionRepository connectionRepository,
                            LiveLogService liveLogService,
                            SimpMessagingTemplate messagingTemplate) {
        this.logRepository = logRepository;
        this.connectionRepository = connectionRepository;
        this.liveLogService = liveLogService;
        this.messagingTemplate = messagingTemplate;
    }

    // =====================================================
    // START MIGRATION
    // =====================================================
    @Async
    public void startMigration(MigrationRequest request) {
    	
    	liveLogService.send(">>> MIGRATION STARTED <<<");

        String jobId = UUID.randomUUID().toString();
        runningJobs.add(jobId);

        DbConnection sourceConn = connectionRepository.findById(
                request.getSourceConnectionId()
        ).orElseThrow(() -> new RuntimeException("Source connection not found"));

        DbConnection targetConn = connectionRepository.findById(
                request.getTargetConnectionId()
        ).orElseThrow(() -> new RuntimeException("Target connection not found"));

        DataSource sourceDS = DataSourceFactory.create(sourceConn);
        DataSource targetDS = DataSourceFactory.create(targetConn);

        String schema = request.getSchemaName();
        String[] tables = request.getTableNames();

        int totalTables = tables.length;
        int completedTables = 0;

        try (Connection source = sourceDS.getConnection();
             Connection target = targetDS.getConnection()) {

            for (String table : tables) {

                completedTables++;
                int rowCount = 0;

                String sourceTable =
                        (schema != null && !schema.isBlank())
                                ? schema + "." + table
                                : table;

                boolean schemaExists = oracleUserExists(target, schema);

                String targetTable =
                        schemaExists
                                ? schema.toUpperCase() + "." + table.toUpperCase()
                                : table.toUpperCase();

                liveLogService.send("Starting table: " + sourceTable);

                try {
                    // 1. CREATE TARGET TABLE IF NEEDED
                    createTargetTableIfNotExists(source, target, schema, table);

                    // 2. READ SOURCE DATA
                    Statement selectStmt = source.createStatement();
                    ResultSet rs = selectStmt.executeQuery(
                            "SELECT * FROM " + sourceTable
                    );

                    ResultSetMetaData srcMeta = rs.getMetaData();
                    int columnCount = srcMeta.getColumnCount();

                    // 3. READ TARGET COLUMN TYPES (ORACLE TRUTH)
                    DatabaseMetaData targetMeta = target.getMetaData();
                    ResultSet targetCols = targetMeta.getColumns(
                            null,
                            schemaExists ? schema.toUpperCase() : null,
                            table.toUpperCase(),
                            "%"
                    );

                    List<Integer> targetTypes = new ArrayList<>();
                    while (targetCols.next()) {
                        targetTypes.add(targetCols.getInt("DATA_TYPE"));
                    }

                    // 4. BUILD INSERT SQL WITH COLUMN LIST
                    StringBuilder insertSql = new StringBuilder();
                    insertSql.append("INSERT INTO ").append(targetTable).append(" (");

                    for (int i = 1; i <= columnCount; i++) {
                        insertSql.append(srcMeta.getColumnName(i).toUpperCase()).append(",");
                    }
                    insertSql.setLength(insertSql.length() - 1);
                    insertSql.append(") VALUES (");

                    for (int i = 0; i < columnCount; i++) {
                        insertSql.append("?,");
                    }
                    insertSql.setLength(insertSql.length() - 1);
                    insertSql.append(")");

                    PreparedStatement insertStmt =
                            target.prepareStatement(insertSql.toString());

                    int batch = 0;

                    // 5. INSERT DATA (TARGET-TYPE AWARE)
                    while (rs.next()) {

                        for (int i = 1; i <= columnCount; i++) {

                            Object value = rs.getObject(i);
                            int targetType = targetTypes.get(i - 1);

                            if (value == null) {
                                insertStmt.setNull(i, targetType);
                            }
                            else if (targetType == Types.CLOB) {
                                insertStmt.setString(i, rs.getString(i));
                            }
                            else if (targetType == Types.DATE ||
                                     targetType == Types.TIMESTAMP) {
                                insertStmt.setTimestamp(i, rs.getTimestamp(i));
                            }
                            else {
                                insertStmt.setObject(i, value);
                            }
                        }

                        insertStmt.addBatch();
                        batch++;
                        rowCount++;

                        if (batch == 500) {
                            insertStmt.executeBatch();
                            batch = 0;
                        }
                    }

                    if (batch > 0) {
                        insertStmt.executeBatch();
                    }

                    logRepository.save(
                            new MigrationLog(jobId, sourceTable, rowCount, "SUCCESS", null)
                    );

                    liveLogService.send(
                            "Completed table: " + sourceTable + " | Rows: " + rowCount
                    );

                } catch (Exception ex) {

                    logRepository.save(
                            new MigrationLog(
                                    jobId,
                                    sourceTable,
                                    rowCount,
                                    "FAILED",
                                    ex.getMessage()
                            )
                    );

                    liveLogService.send(
                            "FAILED table: " + sourceTable + " | " + ex.getMessage()
                    );
                }

                int percent = (completedTables * 100) / totalTables;
                messagingTemplate.convertAndSend("/topic/progress", percent);
            }

            liveLogService.send("Migration finished. Job ID: " + jobId);

        } catch (Exception e) {
            liveLogService.send("Migration failed: " + e.getMessage());
        } finally {
            runningJobs.remove(jobId);
        }
    }


    // =====================================================
    // CREATE TARGET TABLE IF NOT EXISTS
    // =====================================================
    private void createTargetTableIfNotExists(
            Connection source,
            Connection target,
            String schema,
            String table
    ) throws Exception {

        DatabaseMetaData targetMeta = target.getMetaData();

        boolean schemaExists = oracleUserExists(target, schema);

        ResultSet rs = targetMeta.getTables(
                null,
                schemaExists ? schema.toUpperCase() : null,
                table.toUpperCase(),
                new String[]{"TABLE"}
        );


        if (rs.next()) {
            return;
        }

        liveLogService.send("Creating target table: " + table);

        ResultSetMetaData srcMeta =
                source.createStatement()
                      .executeQuery(
                          "SELECT * FROM " +
                          (schema != null ? schema + "." : "") + table + " WHERE 1=0"
                      )
                      .getMetaData();

        String targetTableName;

        if (!schemaExists || schema == null || "public".equalsIgnoreCase(schema)) {
            targetTableName = table.toUpperCase();
        } else {
            targetTableName = schema.toUpperCase() + "." + table.toUpperCase();
        }

        // ===== 4. BUILD DDL =====
        StringBuilder ddl = new StringBuilder();
        ddl.append("CREATE TABLE ")
           .append(targetTableName)
           .append(" (");

        for (int i = 1; i <= srcMeta.getColumnCount(); i++) {
            ddl.append(srcMeta.getColumnName(i).toUpperCase())
               .append(" ")
               .append(mapTypeToOracle(srcMeta, i))
               .append(",");
        }

        ddl.setLength(ddl.length() - 1);
        ddl.append(")");

        // ===== 5. EXECUTE =====
        target.createStatement().execute(ddl.toString());
    }

    // =====================================================
    // TYPE MAPPING
    // =====================================================
    private String mapTypeToOracle(ResultSetMetaData meta, int i) throws Exception {

        int type = meta.getColumnType(i);
        int size = meta.getColumnDisplaySize(i);

        return switch (type) {

            case Types.INTEGER, Types.SMALLINT ->
                    "NUMBER";

            case Types.BIGINT ->
                    "NUMBER(19)";

            case Types.DECIMAL, Types.NUMERIC -> {

                int precision = meta.getPrecision(i);
                int scale = meta.getScale(i);

                // Oracle limits
                if (precision <= 0 || precision > 38) {
                    precision = 38;
                }

                if (scale < 0) {
                    scale = 0;
                }

                if (scale > precision) {
                    scale = precision;
                }

                yield "NUMBER(" + precision + "," + scale + ")";
            }


            case Types.DATE ->
                    "DATE";

            case Types.TIMESTAMP ->
                    "TIMESTAMP";

            case Types.VARCHAR, Types.CHAR -> {
                // 🔥 CRITICAL FIX
                if (size <= 0 || size > 4000) {
                    yield "CLOB";
                }
                yield "VARCHAR2(" + size + ")";
            }

            case Types.BOOLEAN ->
                    "NUMBER(1)";

            default ->
                    "CLOB"; // safest fallback
        };
    }


    // =====================================================
    // LOAD SOURCE TABLES (AJAX)
    // =====================================================
    public List<String> getSourceTables(Long sourceId, String schema) {

        DbConnection connInfo = connectionRepository.findById(sourceId)
                .orElseThrow(() -> new RuntimeException("Source connection not found"));

        List<String> tables = new ArrayList<>();

        try (Connection conn =
                     DataSourceFactory.create(connInfo).getConnection()) {

            DatabaseMetaData meta = conn.getMetaData();

            ResultSet rs = meta.getTables(
                    conn.getCatalog(),
                    schema,
                    "%",
                    new String[]{"TABLE"}
            );

            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME"));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load tables", e);
        }

        return tables;
    }
    public void resumeJob(String jobId) {
        List<MigrationLog> failed =
                logRepository.findByJobIdAndStatus(jobId, "FAILED");

        for (MigrationLog log : failed) {
            liveLogService.send("Resume requested for table: " + log.getTableName());
            // re-run logic hook
        }
    }
    
    
    private boolean oracleUserExists(Connection target, String schema) {
        if (schema == null || schema.isBlank()) return false;

        try (PreparedStatement ps = target.prepareStatement(
                "SELECT 1 FROM all_users WHERE username = ?")) {
            ps.setString(1, schema.toUpperCase());
            return ps.executeQuery().next();
        } catch (Exception e) {
            return false;
        }
    }
    public List<MigrationLog> getLogsByJob(String jobId) {
        return logRepository.findByJobIdOrderByLogTimeDesc(jobId);
    }
    public void cancelMigration(Long jobId) {
        // future: interrupt job thread / update status
        System.out.println("Cancel requested for job " + jobId);
    }

    // =====================================================
    // DASHBOARD
    // =====================================================
    public long countJobs() {
        return logRepository.count();
    }

    public long countFailedJobs() {
        return logRepository.countByStatus("FAILED");
    }

    public long totalRowsMigrated() {
        return logRepository.sumRows();
    }

    public long countRunningJobs() {
        return runningJobs.size();
    }
}
