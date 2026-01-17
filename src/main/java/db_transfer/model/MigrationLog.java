package db_transfer.model;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "migration_log")
public class MigrationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_id", length = 100)
    private String jobId;

    @Column(name = "table_name", nullable = false)
    private String tableName;

    @Column(name = "rows_migrated")
    private int rowsMigrated;

    @Column(name = "status", length = 20)
    private String status; // SUCCESS / FAILED

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "log_time", nullable = false)
    private LocalDateTime logTime;

    // =====================
    // CONSTRUCTORS
    // =====================
    public MigrationLog() {
        this.logTime = LocalDateTime.now();
    }

    public MigrationLog(String jobId,
                        String tableName,
                        int rowsMigrated,
                        String status,
                        String errorMessage) {
        this.jobId = jobId;
        this.tableName = tableName;
        this.rowsMigrated = rowsMigrated;
        this.status = status;
        this.errorMessage = errorMessage;
        this.logTime = LocalDateTime.now();
    }

    // =====================
    // GETTERS & SETTERS
    // =====================
    public Long getId() {
        return id;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public int getRowsMigrated() {
        return rowsMigrated;
    }

    public void setRowsMigrated(int rowsMigrated) {
        this.rowsMigrated = rowsMigrated;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getLogTime() {
        return logTime;
    }

    public void setLogTime(LocalDateTime logTime) {
        this.logTime = logTime;
    }
}