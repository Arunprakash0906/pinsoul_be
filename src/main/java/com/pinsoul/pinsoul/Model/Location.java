package com.pinsoul.pinsoul.Model;

import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Location {
    private Long locationID;
    private Long userloginId;

    private String place;
    private String category;

    private Double latitude;
    private Double longitude;

    private String description;
    private OffsetDateTime dateTime;
    private String link;
}
