package com.myalert.model;

import java.util.List;

import lombok.Data;

@Data
public class Incidents {
    private String assignmentGroup;
    private String incidentNumber;
    private String priority;
    private List<String> userIdList;
    private String userId;
    private String logged_at;
}
