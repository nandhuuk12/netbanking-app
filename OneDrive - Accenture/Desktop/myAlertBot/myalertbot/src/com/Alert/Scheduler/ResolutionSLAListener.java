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
public class ResolutionSLAListener extends QuartzInitializerListener {

    @Override
	public void contextInitialized(ServletContextEvent sce) {

        super.contextInitialized(sce);
        ServletContext ctx = sce.getServletContext();
        JobDataMap newJobDataMap = new JobDataMap();
        StdSchedulerFactory factory = (StdSchedulerFactory) ctx.getAttribute(QUARTZ_FACTORY_KEY);
        try {

            Map<String, String> maps = Configurations.GetConfig();
            Scheduler scheduler = factory.getScheduler();
            JobDetail jobDetail = JobBuilder.newJob(com.Alert.Scheduler.ResolutionSLAScheduler.class).usingJobData(newJobDataMap).build();
            Trigger trigger = TriggerBuilder.newTrigger().withIdentity("resolutionSLAScheduler")
                    .withSchedule(CronScheduleBuilder.cronSchedule(maps.get("resolutionSLAScheduler"))).startNow().build();
            scheduler.scheduleJob(jobDetail, trigger);
            scheduler.start();

        } catch (Exception e) {
            ctx.log("There was an error scheduling the job.", e);
        }
    }
}
