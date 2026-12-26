package com.pinsoul.pinsoul.Controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pinsoul.pinsoul.Model.GeocodedPlace;
import com.pinsoul.pinsoul.Model.Location;
import com.pinsoul.pinsoul.Service.GeocodingService;
import com.pinsoul.pinsoul.Service.LocationService;

@RestController
@RequestMapping("/location")
@CrossOrigin(origins = "${pinsoul.frontend-origin:http://localhost:5173}", allowCredentials = "true")
public class LocationController {
  private static final int MAX_PLACE_LENGTH = 200;
  private static final int MAX_DESCRIPTION_LENGTH = 2000;

  private final LocationService locationser;
  private final GeocodingService geocodingService;

  public LocationController(LocationService locationser, GeocodingService geocodingService) {
    this.locationser = locationser;
    this.geocodingService = geocodingService;
  }

  @PostMapping("/add-location")
  public ResponseEntity<?> addLocation(
      @RequestBody Location location,
      Authentication authentication
  ) {
    Integer userId = getAuthenticatedUserId(authentication);
    if (userId == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    String validationError = validateLocation(location);
    if (validationError != null) {
      return ResponseEntity.badRequest().body(validationError);
    }
    location.setUserloginId(userId.longValue());
    return ResponseEntity.status(HttpStatus.CREATED).body(locationser.addLocation(location));
  }

  @GetMapping("/get-location/{userloginId}")
  public ResponseEntity<?> getLocation(
      @PathVariable Long userloginId,
      Authentication authentication
  ) {
    ResponseEntity<Void> accessError = validateUserAccess(userloginId, authentication);
    if (accessError != null) return accessError;
    Location location = locationser.getLocation(userloginId);
    if (location != null) {
      return ResponseEntity.ok(location);
    }
    return ResponseEntity.notFound().build();
  }
  @GetMapping("/get-category/{userloginId}/{category}")
  public ResponseEntity<?> getCategory(
      @PathVariable Long userloginId,
      @PathVariable String category,
      Authentication authentication
  ) {
    ResponseEntity<Void> accessError = validateUserAccess(userloginId, authentication);
    if (accessError != null) return accessError;
    Location location = locationser.getCategory(userloginId, category);
    if (location != null) {
      return ResponseEntity.ok(location);
    }
    return ResponseEntity.notFound().build();
  }

  @GetMapping("/get-locations/{userloginId}")
  public ResponseEntity<?> getLocations(
      @PathVariable Long userloginId,
      Authentication authentication
  ) {
    ResponseEntity<Void> accessError = validateUserAccess(userloginId, authentication);
    if (accessError != null) return accessError;
    return ResponseEntity.ok(locationser.getLocations(userloginId));
  }

  @GetMapping("/my-locations")
  public ResponseEntity<List<Location>> getMyLocations(Authentication authentication) {
    Integer userId = getAuthenticatedUserId(authentication);
    if (userId == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    return ResponseEntity.ok(locationser.getLocations(userId.longValue()));
  }

  @DeleteMapping("/my-locations/{locationId}")
  public ResponseEntity<Void> deleteMyLocation(
      @PathVariable Long locationId,
      Authentication authentication
  ) {
    Integer userId = getAuthenticatedUserId(authentication);
    if (userId == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    if (!locationser.deleteLocation(locationId, userId.longValue())) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/geocode")
  public ResponseEntity<?> geocodePlace(
      @RequestParam String place,
      Authentication authentication
  ) {
    String normalizedPlace = place.trim();
    if (normalizedPlace.isEmpty() || normalizedPlace.length() > 200) {
      return ResponseEntity.badRequest().build();
    }

    if (getAuthenticatedUserId(authentication) == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    GeocodedPlace result = geocodingService.geocode(normalizedPlace);
    return result == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(result);
  }

  private Integer getAuthenticatedUserId(Authentication authentication) {
    if (authentication == null || authentication.getPrincipal() == null) {
      return null;
    }
    if (authentication.getAuthorities().stream()
        .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"))) {
      return null;
    }
    try {
      return Integer.valueOf(authentication.getPrincipal().toString());
    } catch (NumberFormatException exception) {
      return null;
    }
  }

  private ResponseEntity<Void> validateUserAccess(
      Long requestedUserId,
      Authentication authentication
  ) {
    if (requestedUserId == null || requestedUserId <= 0) {
      return ResponseEntity.badRequest().build();
    }
    Integer authenticatedUserId = getAuthenticatedUserId(authentication);
    if (authenticatedUserId == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    if (authenticatedUserId.longValue() != requestedUserId.longValue()) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
    return null;
  }

  private String validateLocation(Location location) {
    if (location == null || location.getPlace() == null || location.getPlace().isBlank()) {
      return "A location name is required.";
    }
    if (location.getPlace().trim().length() > MAX_PLACE_LENGTH) {
      return "The location name must be 200 characters or fewer.";
    }
    if (location.getCategory() == null || location.getCategory().isBlank()) {
      return "A location category is required.";
    }
    if (
        location.getLatitude() == null
        || !Double.isFinite(location.getLatitude())
        || location.getLatitude() < -90
        || location.getLatitude() > 90
        || location.getLongitude() == null
        || !Double.isFinite(location.getLongitude())
        || location.getLongitude() < -180
        || location.getLongitude() > 180
    ) {
      return "Valid latitude and longitude coordinates are required.";
    }
    if (location.getDescription() != null && location.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
      return "The location description must be 2000 characters or fewer.";
    }
    location.setPlace(location.getPlace().trim());
    if (location.getDescription() != null) {
      location.setDescription(location.getDescription().trim());
    }
    return null;
  }

}
