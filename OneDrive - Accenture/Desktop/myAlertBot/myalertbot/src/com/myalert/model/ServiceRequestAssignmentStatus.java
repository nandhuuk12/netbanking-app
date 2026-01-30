package com.myalert.model;

import lombok.Data;

@Data
public class ServiceRequestAssignmentStatus {
    private String taskNumber;
    private String assignmentGroup;
    private String assignee;
    private String assignmentStatus;
    private String createdTime;
    private String requestItem;
    private String priority;
}
