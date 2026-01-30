package com.myalert.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Message {
    private String alertId;
    private String alertTypeId;
    private String alertDescription;
    private String loggedAt;
    private String updatedAt;
    private String incidentEligible;
    private String incidentCreated;
    private String urgency;
    private String impact;
}
