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

class LocationServiceImplTest {
    private LocationRepository locationRepository;
    private UserActivityRepository userActivityRepository;
    private LocationServiceImpl locationService;

    @BeforeEach
    void setUp() {
        locationRepository = mock(LocationRepository.class);
        userActivityRepository = mock(UserActivityRepository.class);
        locationService = new LocationServiceImpl(locationRepository, userActivityRepository);
    }

    @Test
    void deletesLocationForSessionOwnerAndRecordsActivity() {
        when(locationRepository.deleteByLocationIdAndUserLoginId(42L, 17L)).thenReturn(true);

        assertTrue(locationService.deleteLocation(42L, 17L));

        verify(locationRepository).deleteByLocationIdAndUserLoginId(42L, 17L);
        verify(userActivityRepository).save(17L, "LOCATION_DELETED", "Deleted location 42");
    }

    @Test
    void doesNotRecordActivityWhenLocationWasNotOwnedOrFound() {
        when(locationRepository.deleteByLocationIdAndUserLoginId(42L, 17L)).thenReturn(false);

        assertFalse(locationService.deleteLocation(42L, 17L));

        verify(userActivityRepository, never()).save(17L, "LOCATION_DELETED", "Deleted location 42");
    }
}
