package com.myalert.model;

import java.util.List;

import lombok.Data;

@Data
public class YMRequest {
    private String functionName;
    private List<Incidents> args;
}
