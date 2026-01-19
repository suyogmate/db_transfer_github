package db_transfer.model;

public class TableStats {

    private String tableName;
    private long rows;

    public TableStats(String tableName, long rows) {
        this.tableName = tableName;
        this.rows = rows;
    }

    public String getTableName() {
        return tableName;
    }

    public long getRows() {
        return rows;
    }
}
