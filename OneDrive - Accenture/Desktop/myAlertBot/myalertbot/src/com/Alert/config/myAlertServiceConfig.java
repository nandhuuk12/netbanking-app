package com.Alert.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
@ComponentScan(basePackages={"com.myalert.biz","com.myalert.utils","com.myalert.DAOImpl"})
public class myAlertServiceConfig {

	private final static int CORE_POOL_SIZE = 25,MAX_POOL_SIZE = 25,QUEUE_CAPACITY = 50;
	@Bean(name = "threadPoolTaskExecutor")
    public TaskExecutor threadPoolTaskExecutor() {

		ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
		taskExecutor.setCorePoolSize(CORE_POOL_SIZE);
		taskExecutor.setMaxPoolSize(MAX_POOL_SIZE);
		taskExecutor.setQueueCapacity(QUEUE_CAPACITY);
        return taskExecutor;
    }
}
