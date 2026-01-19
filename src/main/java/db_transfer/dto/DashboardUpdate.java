package db_transfer.dto;

public class DashboardUpdate {

    private long successCount;
    private long failedCount;

    public DashboardUpdate(long successCount, long failedCount) {
        this.successCount = successCount;
        this.failedCount = failedCount;
    }

    public long getSuccessCount() {
        return successCount;
    }

    public long getFailedCount() {
        return failedCount;
    }
}
