package com.pinsoul.pinsoul.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pinsoul.pinsoul.Model.Location;
import com.pinsoul.pinsoul.Repository.LocationRepository;
import com.pinsoul.pinsoul.Repository.UserActivityRepository;

@Service 
public class LocationServiceImpl implements LocationService {
    private final LocationRepository locationrepo;
    private final UserActivityRepository userActivityRepository;

    public LocationServiceImpl(
        LocationRepository locationrepo,
        UserActivityRepository userActivityRepository
    ) {
        this.locationrepo = locationrepo;
        this.userActivityRepository = userActivityRepository;
    }

    @Override
    @Transactional
    public String addLocation(Location location) {
        String response = locationrepo.save(location);
        userActivityRepository.save(
            location.getUserloginId(),
            "LOCATION_SAVED",
            "Saved a location: " + location.getPlace()
        );
        return response;
    }

    @Override
    public Location getLocation(Long userloginId) {
        return locationrepo.findLatestByUserLoginId(userloginId);
    }

    @Override
    public Location getCategory(Long userloginId, String category) {
        return locationrepo.findLatestByUserLoginIdAndCategory(userloginId, category);
    }

    @Override
    public List<Location> getLocations(Long userloginId) {
        return locationrepo.findAllByUserLoginId(userloginId);
    }

    @Override
    @Transactional
    public boolean deleteLocation(Long locationId, Long userloginId) {
        boolean deleted = locationrepo.deleteByLocationIdAndUserLoginId(locationId, userloginId);
        if (deleted) {
            userActivityRepository.save(userloginId, "LOCATION_DELETED", "Deleted location " + locationId);
        }
        return deleted;
    }

}
