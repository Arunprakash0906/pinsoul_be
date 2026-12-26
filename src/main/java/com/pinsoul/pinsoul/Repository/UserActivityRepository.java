package com.pinsoul.pinsoul.Repository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.pinsoul.pinsoul.Model.AdminDashboardSummary;
import com.pinsoul.pinsoul.Model.UserActivity;

@Repository
public class UserActivityRepository {
    private final JdbcTemplate jdbc;

    public UserActivityRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void save(Long userloginId, String activityType, String activityDescription) {
        jdbc.update(
            """
                INSERT INTO useractivity
                    (userloginid, activitytype, activitydescription, activitytime)
                VALUES (?, ?, ?, CURRENT_TIMESTAMP)
                """,
            userloginId,
            activityType,
            activityDescription
        );
    }

    public long countToday() {
        Long count = jdbc.queryForObject(
            """
                SELECT COUNT(*) FROM useractivity
                WHERE activitytime >= CURRENT_DATE
                  AND activitytime < CURRENT_DATE + INTERVAL '1 day'
                """,
            Long.class
        );
        return count == null ? 0 : count;
    }

    public List<UserActivity> findRecent(int limit) {
        return jdbc.query(
            """
                SELECT activityid, userloginid, activitytype, activitydescription, activitytime
                FROM useractivity
                ORDER BY activitytime DESC, activityid DESC
                LIMIT ?
                """,
            (resultSet, rowNumber) -> new UserActivity(
                resultSet.getLong("activityid"),
                resultSet.getLong("userloginid"),
                resultSet.getString("activitytype"),
                resultSet.getString("activitydescription"),
                resultSet.getObject("activitytime", OffsetDateTime.class)
            ),
            limit
        );
    }

    public List<AdminDashboardSummary.DailyActivityCount> findDailyActivityForLastWeek() {
        return jdbc.query(
            """
                SELECT CAST(day_series.day AS DATE) AS activity_date,
                       COUNT(activity.activityid) AS activity_count
                FROM generate_series(
                    CURRENT_DATE - 6, CURRENT_DATE, INTERVAL '1 day'
                ) AS day_series(day)
                LEFT JOIN useractivity activity
                    ON activity.activitytime >= CAST(day_series.day AS DATE)
                   AND activity.activitytime < CAST(day_series.day AS DATE) + INTERVAL '1 day'
                GROUP BY CAST(day_series.day AS DATE)
                ORDER BY activity_date
                """,
            (resultSet, rowNumber) -> new AdminDashboardSummary.DailyActivityCount(
                    resultSet.getObject("activity_date", LocalDate.class).toString(),
                resultSet.getLong("activity_count")
            )
        );
    }
}
