package com.myalert.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CallStatusResponse {

    private String incidentId;
    private String assignmentGroup;
    private String callNumber;
    private String sid;
    private String callStatus;
    private String priority;
    private String callTIme;
    private int alertId;

}
