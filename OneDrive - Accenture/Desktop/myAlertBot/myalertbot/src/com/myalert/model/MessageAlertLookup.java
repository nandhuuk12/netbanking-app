package com.myalert.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MessageAlertLookup {

    private String lookupId;
    private String alertTypeId;
    private String alertDescription;
    private String assignmentGroup;
    private String priority;
    private String serviceOffering;
    private String service;
    private String urgency;
    private String impact;
}
