package com.pinsoul.pinsoul.Repository;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.pinsoul.pinsoul.Exception.LocationException;
import com.pinsoul.pinsoul.Model.Location;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

@Repository 
public class LocationRepository {
    private final JdbcTemplate jdbc;

    private final RowMapper<Location> locationRowMapper = this::mapLocation;

    public LocationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public String save(Location location) {
        String sql = """
            INSERT INTO location
                (userloginid, place, category, latitude, longitude, description, date_time, link)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try {
            int result = jdbc.update(
                sql,
                location.getUserloginId(),
                location.getPlace(),
                location.getCategory(),
                location.getLatitude(),
                location.getLongitude(),
                location.getDescription(),
                location.getDateTime(),
                location.getLink()
            );
            if (result > 0) {
                return "Location added successfully";
            }
            throw new LocationException("Unable to add location");
        } catch (DataAccessException e) {
            throw new LocationException("Unable to add location");
        }
    }

    public Location findLatestByUserLoginId(Long userloginId) {
        String sql = """
            SELECT locationid, userloginid, place, category, latitude, longitude,
                   description, date_time, link
            FROM location
            WHERE userloginid = ?
            ORDER BY date_time DESC
            LIMIT 1
            """;
        return findOne(sql, userloginId);
    }

    public Location findLatestByUserLoginIdAndCategory(Long userloginId, String category) {
        String sql = """
            SELECT locationid, userloginid, place, category, latitude, longitude,
                   description, date_time, link
            FROM location
            WHERE userloginid = ? AND category = ?
            ORDER BY date_time DESC
            LIMIT 1
            """;
        return findOne(sql, userloginId, category);
    }

    public List<Location> findAllByUserLoginId(Long userloginId) {
        return findMany(
            """
                SELECT locationid, userloginid, place, category, latitude, longitude,
                       description, date_time, link
                FROM location
                WHERE userloginid = ?
                ORDER BY date_time DESC
                """,
            userloginId
        );
    }

    public boolean deleteByLocationIdAndUserLoginId(Long locationId, Long userloginId) {
        try {
            return jdbc.update(
                "DELETE FROM location WHERE locationid = ? AND userloginid = ?",
                locationId,
                userloginId
            ) > 0;
        } catch (DataAccessException e) {
            throw new LocationException("Unable to delete location");
        }
    }

    private Location findOne(String sql, Object... parameters) {
        try {
            List<Location> locations = jdbc.query(sql, locationRowMapper, parameters);
            return locations.isEmpty() ? null : locations.get(0);
        } catch (DataAccessException e) {
            throw new LocationException("Unable to retrieve location");
        }
    }

    private List<Location> findMany(String sql, Object... parameters) {
        try {
            return jdbc.query(sql, locationRowMapper, parameters);
        } catch (DataAccessException e) {
            throw new LocationException("Unable to retrieve locations");
        }
    }

    private Location mapLocation(ResultSet resultSet, int rowNumber) throws SQLException {
        return new Location(
            resultSet.getLong("locationid"),
            resultSet.getLong("userloginid"),
            resultSet.getString("place"),
            resultSet.getString("category"),
            resultSet.getObject("latitude", Double.class),
            resultSet.getObject("longitude", Double.class),
            resultSet.getString("description"),
            resultSet.getObject("date_time", OffsetDateTime.class),
            resultSet.getString("link")
        );
    }

    public List<Location> findAll() {
        String sql = """
            SELECT locationid, userloginid, place, category, latitude, longitude,
                   description, date_time, link
            FROM location
            ORDER BY locationid
            """;
        try {
            return jdbc.query(sql, locationRowMapper);
        } catch (DataAccessException e) {
            throw new LocationException("Unable to retrieve locations");
        }
    }

    public long countAll() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM location", Long.class);
        return count == null ? 0 : count;
    }

    public long countToday() {
        Long count = jdbc.queryForObject(
            """
                SELECT COUNT(*) FROM location
                WHERE date_time >= CURRENT_DATE
                  AND date_time < CURRENT_DATE + INTERVAL '1 day'
                """,
            Long.class
        );
        return count == null ? 0 : count;
    }

    public List<com.pinsoul.pinsoul.Model.AdminDashboardSummary.CategoryCount> findCategoryCounts() {
        return jdbc.query(
            """
                SELECT COALESCE(category, 'Uncategorized') AS category, COUNT(*) AS location_count
                FROM location
                GROUP BY category
                ORDER BY location_count DESC, category
                LIMIT 6
                """,
            (resultSet, rowNumber) ->
                new com.pinsoul.pinsoul.Model.AdminDashboardSummary.CategoryCount(
                    resultSet.getString("category"),
                    resultSet.getLong("location_count")
                )
        );
    }
}
