package db_transfer.model;

public class MigrationRequest {

    private Long sourceConnectionId;
    private Long targetConnectionId;

    private String schemaName;
    private String tableName;

    private boolean structureOnly;
    private boolean dataOnly;

    private String[] tableNames;
    
    public MigrationRequest() {
    }

    public Long getSourceConnectionId() {
        return sourceConnectionId;
    }

    public void setSourceConnectionId(Long sourceConnectionId) {
        this.sourceConnectionId = sourceConnectionId;
    }

    public Long getTargetConnectionId() {
        return targetConnectionId;
    }

    public void setTargetConnectionId(Long targetConnectionId) {
        this.targetConnectionId = targetConnectionId;
    }

    public String getSchemaName() {
        return schemaName;
    }

    public void setSchemaName(String schemaName) {
        this.schemaName = schemaName;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public boolean isStructureOnly() {
        return structureOnly;
    }

    public void setStructureOnly(boolean structureOnly) {
        this.structureOnly = structureOnly;
    }

    public boolean isDataOnly() {
        return dataOnly;
    }

    public void setDataOnly(boolean dataOnly) {
        this.dataOnly = dataOnly;
    }

	public String[] getTableNames() {
		return tableNames;
	}

	public void setTableNames(String[] tableNames) {
		this.tableNames = tableNames;
	}
}