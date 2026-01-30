package com.myalert.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ShiftRoasterBean implements Comparable<ShiftRoasterBean> {

    private long alertId;
    private String applicationGroup;
    private String assignmentGroup;
    private String priority;
    private long startMinutes;
    private long endMinutes;
    private int offset;
    private String callNumber;
    private String updatedOn;
    private String updatedBy;
    private String enabled;
    private String callStartTime;
    private String callEndTime;
    private String weekStartDate;
    private String weekEndDate;
    private int startDay;
    private int endDay;
    private String timeZone;
    private String application;
    private String commChannel;
    private String updatedUserId;
    private String updatedTime;
    private String resourceId;


    @Override
    public int compareTo(ShiftRoasterBean mapping) {

        int diff;
        if (this.getWeekStartDate().equalsIgnoreCase(mapping.getWeekStartDate())
                && this.getWeekEndDate().equalsIgnoreCase(mapping.getWeekEndDate())) {
            if (this.getAssignmentGroup().equalsIgnoreCase(mapping.getAssignmentGroup())) {
                diff = 0;
            } else {
                diff = this.getAssignmentGroup().compareToIgnoreCase(mapping.getAssignmentGroup());
            }
        } else {
            diff = -1;
        }
        return diff;

    }
}
