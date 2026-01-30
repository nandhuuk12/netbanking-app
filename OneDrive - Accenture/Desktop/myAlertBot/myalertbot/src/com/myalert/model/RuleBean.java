package com.myalert.model;

import lombok.Data;

@Data
public class RuleBean {
    private String ruleId;
    private String bundleId;
    private String assignmentGroup;
    private String serviceOffering;
    private String priority;
    private long startMinutes;
    private long endMinutes;
    private String ruleName;
    private String enabled;
}
