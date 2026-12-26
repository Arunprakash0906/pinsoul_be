package com.pinsoul.pinsoul.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import com.pinsoul.pinsoul.Model.AdminCredentials;
import com.pinsoul.pinsoul.Model.LoginResponse;
import com.pinsoul.pinsoul.Model.AdminDashboardSummary;
import com.pinsoul.pinsoul.Model.Location;
import com.pinsoul.pinsoul.Model.UserActivity;
import com.pinsoul.pinsoul.Model.UserLogin;
import com.pinsoul.pinsoul.Service.AdminService;
import com.pinsoul.pinsoul.Security.JwtService;

@RestController
@RequestMapping({"/admin", "/admin-api"})
@CrossOrigin(origins = "${pinsoul.admin-frontend-origin:http://localhost:5174}", allowCredentials = "true")
public class AdminController {
    private final AdminService adminService;
    private final JwtService jwtService;

    public AdminController(AdminService adminService, JwtService jwtService) {
        this.adminService = adminService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AdminCredentials credentials) {
        if (!adminService.authenticate(credentials.username(), credentials.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = jwtService.generateToken("admin", "ADMIN");
        return ResponseEntity.ok(new LoginResponse(
            "ADMIN",
            null,
            token,
            "Bearer",
            jwtService.getExpirationMs()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/all-users")
    public ResponseEntity<List<UserLogin>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/all-locations")
    public ResponseEntity<List<Location>> getAllLocations() {
        return ResponseEntity.ok(adminService.getAllLocations());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardSummary> getDashboardSummary() {
        return ResponseEntity.ok(adminService.getDashboardSummary());
    }

    @GetMapping("/recent-activities")
    public ResponseEntity<List<UserActivity>> getRecentActivities(
        @RequestParam(defaultValue = "8") int limit
    ) {
        if (limit < 1 || limit > 50) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(adminService.getRecentActivities(limit));
    }
}
