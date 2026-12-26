package com.pinsoul.pinsoul.Service;

import java.util.List;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.pinsoul.pinsoul.Model.AdminDashboardSummary;
import com.pinsoul.pinsoul.Model.UserActivity;
import com.pinsoul.pinsoul.Model.Location;
import com.pinsoul.pinsoul.Model.UserLogin;
import com.pinsoul.pinsoul.Repository.LocationRepository;
import com.pinsoul.pinsoul.Repository.UserActivityRepository;
import com.pinsoul.pinsoul.Repository.UserLoginRepository;

@Service
public class AdminServiceImpl implements AdminService {
    private final LocationRepository locationRepository;
    private final UserLoginRepository userLoginRepository;
    private final UserActivityRepository userActivityRepository;
    private final String adminUsername;
    private final String adminPassword;

    public AdminServiceImpl(
        LocationRepository locationRepository,
        UserLoginRepository userLoginRepository,
        UserActivityRepository userActivityRepository,
        @Value("${pinsoul.admin.username}") String adminUsername,
        @Value("${pinsoul.admin.password}") String adminPassword
    ) {
        this.locationRepository = locationRepository;
        this.userLoginRepository = userLoginRepository;
        this.userActivityRepository = userActivityRepository;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public List<UserLogin> getAllUsers() {
        return userLoginRepository.findAll();
    }

    @Override
    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }

    @Override
    public AdminDashboardSummary getDashboardSummary() {
        return new AdminDashboardSummary(
            userLoginRepository.countAll(),
            locationRepository.countAll(),
            locationRepository.countToday(),
            userActivityRepository.countToday(),
            locationRepository.findCategoryCounts(),
            userActivityRepository.findDailyActivityForLastWeek()
        );
    }

    @Override
    public List<UserActivity> getRecentActivities(int limit) {
        return userActivityRepository.findRecent(limit);
    }

    @Override
    public boolean authenticate(String username, String password) {
        if (username == null || password == null || !matches(adminUsername, username)) {
            return false;
        }

        return matches(adminPassword, password)
            || userLoginRepository.existsByUsernameAndPassword(username, password);
    }

    private boolean matches(String expected, String actual) {
        return expected != null
            && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8)
            );
    }
}
