package com.example.library.vo;

import java.util.List;

/**
 * 首页统计数据，全部由数据库实时统计
 */
public class DashboardStatsVO {

    private Long totalBookCount;
    private Long bookTypeCount;
    private Long readerCount;
    private Long borrowedCount;
    private Long returnedCount;
    private Long availableBookCount;
    private List<CategoryStatVO> categoryStats;

    public Long getTotalBookCount() {
        return totalBookCount;
    }

    public void setTotalBookCount(Long totalBookCount) {
        this.totalBookCount = totalBookCount;
    }

    public Long getBookTypeCount() {
        return bookTypeCount;
    }

    public void setBookTypeCount(Long bookTypeCount) {
        this.bookTypeCount = bookTypeCount;
    }

    public Long getReaderCount() {
        return readerCount;
    }

    public void setReaderCount(Long readerCount) {
        this.readerCount = readerCount;
    }

    public Long getBorrowedCount() {
        return borrowedCount;
    }

    public void setBorrowedCount(Long borrowedCount) {
        this.borrowedCount = borrowedCount;
    }

    public Long getReturnedCount() {
        return returnedCount;
    }

    public void setReturnedCount(Long returnedCount) {
        this.returnedCount = returnedCount;
    }

    public Long getAvailableBookCount() {
        return availableBookCount;
    }

    public void setAvailableBookCount(Long availableBookCount) {
        this.availableBookCount = availableBookCount;
    }

    public List<CategoryStatVO> getCategoryStats() {
        return categoryStats;
    }

    public void setCategoryStats(List<CategoryStatVO> categoryStats) {
        this.categoryStats = categoryStats;
    }
}
