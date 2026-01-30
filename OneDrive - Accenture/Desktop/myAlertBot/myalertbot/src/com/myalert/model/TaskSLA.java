package com.myalert.model;

import lombok.Builder;
import lombok.Data;


@Builder
@Data
public class TaskSLA {

    private String businessTimeLeft;
    private String businessPercentage;
    private String businessDuration;
    private String sla;
    private String state;
    private String taskNumber;
    private String plannedSLAEndTime;
    private String startTime;
    private String schedule;
    private String breached;
}
