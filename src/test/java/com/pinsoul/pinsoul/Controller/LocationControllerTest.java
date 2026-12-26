package com.pinsoul.pinsoul.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pinsoul.pinsoul.Model.Location;
import com.pinsoul.pinsoul.Service.GeocodingService;
import com.pinsoul.pinsoul.Service.LocationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class LocationControllerTest {
    private LocationService locationService;
    private GeocodingService geocodingService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        locationService = mock(LocationService.class);
        geocodingService = mock(GeocodingService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
            new LocationController(locationService, geocodingService)
        ).build();
    }

    @Test
    void creatingLocationRequiresAnAuthenticatedUserSession() throws Exception {
        mockMvc.perform(post("/location/add-location")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"place":"Park","category":"PARK","latitude":40.7,"longitude":-74.0}
                    """))
            .andExpect(status().isUnauthorized());

        verify(locationService, never()).addLocation(any(Location.class));
    }

    @Test
    void locationReadsCannotAccessAnotherUsersData() throws Exception {
        mockMvc.perform(get("/location/get-locations/18")
                .principal(userAuthentication(17)))
            .andExpect(status().isForbidden());

        verify(locationService, never()).getLocations(any());
    }

    @Test
    void geocodingRequiresAnAuthenticatedUserSession() throws Exception {
        mockMvc.perform(get("/location/geocode").param("place", "Central Park"))
            .andExpect(status().isUnauthorized());

        verify(geocodingService, never()).geocode(any());
    }

    @Test
    void creatingLocationRejectsCoordinatesOutsideValidRanges() throws Exception {
        mockMvc.perform(post("/location/add-location")
                .principal(userAuthentication(17))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"userloginId":999,"place":"Park","category":"PARK","latitude":91,"longitude":-74}
                    """))
            .andExpect(status().isBadRequest());

        verify(locationService, never()).addLocation(any(Location.class));
    }

    @Test
    void creatingLocationUsesTheAuthenticatedSessionUser() throws Exception {
        when(locationService.addLocation(any(Location.class))).thenReturn("Location added successfully");

        mockMvc.perform(post("/location/add-location")
                .principal(userAuthentication(17))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"userloginId":999,"place":" Park ","category":"PARK","latitude":40.7,"longitude":-74.0}
                    """))
            .andExpect(status().isCreated());

        org.mockito.ArgumentCaptor<Location> locationCaptor =
            org.mockito.ArgumentCaptor.forClass(Location.class);
        verify(locationService).addLocation(locationCaptor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(17L, locationCaptor.getValue().getUserloginId());
        org.junit.jupiter.api.Assertions.assertEquals("Park", locationCaptor.getValue().getPlace());
    }

    private UsernamePasswordAuthenticationToken userAuthentication(Integer userId) {
        return new UsernamePasswordAuthenticationToken(
            String.valueOf(userId),
            null,
            java.util.List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}
