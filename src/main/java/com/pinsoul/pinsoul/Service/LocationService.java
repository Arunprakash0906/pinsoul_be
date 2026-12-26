package com.pinsoul.pinsoul.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pinsoul.pinsoul.Model.Location;

@Service 
public interface LocationService {

    public String addLocation(Location location);

    public Location getLocation(Long userloginId);
    public Location getCategory(Long userloginId, String category);
    public List<Location> getLocations(Long userloginId);
    public boolean deleteLocation(Long locationId, Long userloginId);

}
