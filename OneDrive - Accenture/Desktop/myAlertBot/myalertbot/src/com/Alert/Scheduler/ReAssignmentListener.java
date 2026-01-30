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
public class ReAssignmentListener extends QuartzInitializerListener{

	final static String ASSIGNMENTGROUP_FILTER_QUERY ="ASSIGNMENTGROUP_FILTER_QUERY";

	@Override
	public void contextInitialized(ServletContextEvent sce) {
        super.contextInitialized(sce);
        ServletContext ctx = sce.getServletContext();
        StdSchedulerFactory factory = (StdSchedulerFactory) ctx.getAttribute(QUARTZ_FACTORY_KEY);
        JobDataMap jobDataMap = new JobDataMap();

        Map<String, String> maps = null;
        String filterQuery =   "";

        try {
        	maps = Configurations.GetConfig();

        	filterQuery = Configurations.getSnowFilterQuery();
        	jobDataMap.put(ASSIGNMENTGROUP_FILTER_QUERY, filterQuery);
            Scheduler scheduler = factory.getScheduler();
            JobDetail jobDetail = JobBuilder.newJob(com.Alert.Scheduler.ReAssignmentScheduler.class).usingJobData(jobDataMap).build();
            Trigger trigger = TriggerBuilder.newTrigger().withIdentity("reAssignmentScheduler").withSchedule(
                    CronScheduleBuilder.cronSchedule(maps.get("reAssignmentScheduler"))).startNow().build();  //For 1 min - (0 0/1 * 1/1 * ? *)  --- For 15 min (	0 0/15 * 1/1 * ? *)
            scheduler.scheduleJob(jobDetail, trigger);
            scheduler.start();
        } catch (Exception e) {
            ctx.log("There was an error scheduling the job.", e);
            //logger.error("Exception in SLAAlertListener : "+ e);
        }
    }
}
