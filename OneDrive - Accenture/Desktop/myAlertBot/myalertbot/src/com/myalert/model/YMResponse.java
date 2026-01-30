package com.myalert.model;


import lombok.Data;

@Data
public class YMResponse {
    private boolean success;
    private String message;
    private YMResponseData data;
}
