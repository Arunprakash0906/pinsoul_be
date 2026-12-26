package com.pinsoul.pinsoul.Model;

import java.util.List;

public record AdminDashboardSummary(
    long totalUsers,
    long totalLocations,
    long locationsToday,
    long activitiesToday,
    List<CategoryCount> locationsByCategory,
    List<DailyActivityCount> activityLast7Days
) {
    public record CategoryCount(String category, long count) {}

    public record DailyActivityCount(String date, long count) {}
}
