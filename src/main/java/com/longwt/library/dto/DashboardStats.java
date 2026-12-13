package com.longwt.library.dto;

import java.util.List;
import java.util.Map;

public class DashboardStats {
    private final long readerCount, activeBookCount, pendingCount, borrowingCount;
    private final List<String> trendLabels, categoryLabels, popularLabels;
    private final List<Long> trendValues, categoryValues, popularValues;
    private final Map<String, Long> statusCounts;

    public DashboardStats(long readerCount, long activeBookCount, long pendingCount, long borrowingCount,
                          List<String> trendLabels, List<Long> trendValues,
                          List<String> categoryLabels, List<Long> categoryValues,
                          List<String> popularLabels, List<Long> popularValues,
                          Map<String, Long> statusCounts) {
        this.readerCount = readerCount; this.activeBookCount = activeBookCount;
        this.pendingCount = pendingCount; this.borrowingCount = borrowingCount;
        this.trendLabels = trendLabels; this.trendValues = trendValues;
        this.categoryLabels = categoryLabels; this.categoryValues = categoryValues;
        this.popularLabels = popularLabels; this.popularValues = popularValues;
        this.statusCounts = statusCounts;
    }
    public long getReaderCount() { return readerCount; }
    public long getActiveBookCount() { return activeBookCount; }
    public long getPendingCount() { return pendingCount; }
    public long getBorrowingCount() { return borrowingCount; }
    public List<String> getTrendLabels() { return trendLabels; }
    public List<Long> getTrendValues() { return trendValues; }
    public List<String> getCategoryLabels() { return categoryLabels; }
    public List<Long> getCategoryValues() { return categoryValues; }
    public List<String> getPopularLabels() { return popularLabels; }
    public List<Long> getPopularValues() { return popularValues; }
    public Map<String, Long> getStatusCounts() { return statusCounts; }
}
