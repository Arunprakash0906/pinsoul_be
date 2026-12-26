package com.pinsoul.pinsoul.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pinsoul.pinsoul.Model.Location;
import com.pinsoul.pinsoul.Model.AdminDashboardSummary;
import com.pinsoul.pinsoul.Model.UserActivity;
import com.pinsoul.pinsoul.Model.UserLogin;

@Service 
public interface AdminService {

    
    public List<UserLogin> getAllUsers();

    public List<Location> getAllLocations();

    public AdminDashboardSummary getDashboardSummary();

    public List<UserActivity> getRecentActivities(int limit);

    public boolean authenticate(String username, String password);

}
