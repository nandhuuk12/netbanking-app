package com.Alert.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {"com.myalert.biz","com.myalert.DAOImpl","com.Alert.Scheduler","com.myalert.rest"})
@Import(myAlertServiceConfig.class)
public class ApplicationConfiguration {
}
