package com.pinsoul.pinsoul.Model;

import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserActivity {
 private Long activityId;

    private Long userloginId;

    private String activityType;

    private String activityDescription;

    private OffsetDateTime activityTime;
}
