package com.Alert.Scheduler;

import java.util.Map;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.annotation.WebListener;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.ee.servlet.QuartzInitializerListener;
import org.quartz.impl.StdSchedulerFactory;

import com.myalert.utils.Configurations;

@WebListener
public class CriticalIncidentListener extends QuartzInitializerListener {

    @Override
	public void contextInitialized(ServletContextEvent sce) {

    	System.out.println("CriticalIncidentListener contextInitialized");
        super.contextInitialized(sce);
        ServletContext ctx = sce.getServletContext();
        JobDataMap newJobDataMap = new JobDataMap();
        StdSchedulerFactory factory = (StdSchedulerFactory) ctx.getAttribute(QUARTZ_FACTORY_KEY);
        try {

        	System.out.println("CriticalIncidentListener contextInitialized Try");
            Map<String, String> maps = Configurations.GetConfig();
            Scheduler scheduler = factory.getScheduler();
            JobDetail jobDetail = JobBuilder.newJob(com.Alert.Scheduler.CriticalIncidentScheduler.class).usingJobData(newJobDataMap).build();
            Trigger trigger = TriggerBuilder.newTrigger().withIdentity("criticalIncUpdateCron")
                    .withSchedule(CronScheduleBuilder.cronSchedule(maps.get("criticalIncUpdateCron"))).startNow().build();
            scheduler.scheduleJob(jobDetail, trigger);
            scheduler.start();
            System.out.println("criticalIncidentScheduler contextInitialized Started");
        } catch (Exception e) {
        	e.printStackTrace();
            ctx.log("There was an error scheduling the criticalIncidentScheduler job.", e);
        }
    }
}
