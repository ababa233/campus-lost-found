package com.campus.lostfound.service;

import java.util.List;

/**
 * 工作台统计数据。
 */
public record DashboardStats(
        long total,
        long open,
        long claimed,
        long returned,
        long recentWeek,
        long lostCount,
        long foundCount,
        List<CategoryStat> categoryStats) {

    public record CategoryStat(String name, long count) {
    }
}
