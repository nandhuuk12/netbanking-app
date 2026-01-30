package com.Alert.config;

import org.springframework.beans.factory.annotation.Value;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AppProperties {
    @Value("${yellowMessenger.connector.url}")
    private String ymEndpoint;
    @Value("${yellowMessenger.token}")
    private String ymToken;
}
