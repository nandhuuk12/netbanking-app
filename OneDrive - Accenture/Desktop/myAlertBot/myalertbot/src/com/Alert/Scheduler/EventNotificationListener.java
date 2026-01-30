package com.Alert.Scheduler;

import java.util.Map;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.annotation.WebListener;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.ee.servlet.QuartzInitializerListener;
import org.quartz.impl.StdSchedulerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.utils.Configurations;

@WebListener
public class EventNotificationListener extends QuartzInitializerListener{
	private static final Logger logger = LoggerFactory.getLogger(EventNotificationListener.class);
	 @Override
	    public void contextInitialized(ServletContextEvent sce) {
	        super.contextInitialized(sce);
	        ServletContext ctx = sce.getServletContext();
	        StdSchedulerFactory factory = (StdSchedulerFactory) ctx.getAttribute(QUARTZ_FACTORY_KEY);
	        try {
	        	logger.info("EventNotificationListener starts");

	        	Map<String, String> maps = Configurations.GetConfig();
	            Scheduler scheduler = factory.getScheduler();
	            JobDetail jobDetail = JobBuilder.newJob(com.Alert.Scheduler.EventNotificationScheduler.class).build();
	            Trigger trigger = TriggerBuilder.newTrigger().withIdentity("eventnotifyscheduler").withSchedule(
	                    CronScheduleBuilder.cronSchedule(maps.get("eventnotifyschedulerCorn"))).startNow().build();  //For 1 min - (0 0/1 * 1/1 * ? *)  --- For 15 min (	0 0/15 * 1/1 * ? *)
	            scheduler.scheduleJob(jobDetail, trigger);
	            scheduler.start();
	        } catch (Exception e) {
	            ctx.log("There was an error scheduling the EventNotificationListener job.", e);
	        }
	    }
}
