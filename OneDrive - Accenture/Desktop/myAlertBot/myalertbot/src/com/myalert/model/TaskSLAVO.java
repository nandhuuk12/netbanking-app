package com.myalert.model;

import lombok.Data;

@Data
public class TaskSLAVO {

    private String business_time_left;
    private String business_percentage;
    private String business_duration;
    private String sla;
    private String stage;
    private String task;
    private String planned_end_time;
    private String start_time;
    private String schedule;
    private String has_breached;
}
