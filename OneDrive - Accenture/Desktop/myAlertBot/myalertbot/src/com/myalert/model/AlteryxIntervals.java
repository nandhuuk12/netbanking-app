package com.myalert.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AlteryxIntervals {
    private String region;
    private String startTime;
    private String endTime;
}