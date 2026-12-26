package com.pinsoul.pinsoul.Service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.pinsoul.pinsoul.Repository.LocationRepository;
import com.pinsoul.pinsoul.Repository.UserActivityRepository;
import com.pinsoul.pinsoul.Repository.UserLoginRepository;

class AdminServiceImplTest {
    private UserLoginRepository userLoginRepository;
    private AdminServiceImpl adminService;

    @BeforeEach
    void setUp() {
        userLoginRepository = mock(UserLoginRepository.class);
        adminService = new AdminServiceImpl(
            mock(LocationRepository.class),
            userLoginRepository,
            mock(UserActivityRepository.class),
            "admin",
            "environment-password"
        );
    }

    @Test
    void authenticatesConfiguredAdminPassword() {
        assertTrue(adminService.authenticate("admin", "environment-password"));
        verify(userLoginRepository, never()).existsByUsernameAndPassword("admin", "environment-password");
    }

    @Test
    void authenticatesConfiguredAdminUsernameUsingDatabasePassword() {
        when(userLoginRepository.existsByUsernameAndPassword("admin", "admin123")).thenReturn(true);

        assertTrue(adminService.authenticate("admin", "admin123"));
    }

    @Test
    void doesNotUseDatabaseCredentialsForOtherUsernames() {
        assertFalse(adminService.authenticate("another-user", "admin123"));
        verify(userLoginRepository, never()).existsByUsernameAndPassword("another-user", "admin123");
    }
}
