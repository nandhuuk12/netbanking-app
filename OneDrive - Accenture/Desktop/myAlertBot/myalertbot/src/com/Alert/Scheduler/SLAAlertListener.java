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

import com.myalert.model.TicketSLA;
import com.myalert.utils.Configurations;

@WebListener
public class SLAAlertListener extends QuartzInitializerListener {

	//private final static Logger logger = LoggerFactory.getLogger(SLAAlertListener.class);

	@Override
	public void contextInitialized(ServletContextEvent sce) {
        super.contextInitialized(sce);
        ServletContext ctx = sce.getServletContext();
        StdSchedulerFactory factory = (StdSchedulerFactory) ctx.getAttribute(QUARTZ_FACTORY_KEY);
        JobDataMap jobDataMap = new JobDataMap();

        try {
        	Map<String, String> maps = Configurations.GetConfig();
        	Map<String,TicketSLA> slaMap=Configurations.getTicketSLA();

        	jobDataMap.put("slaMap", slaMap);
            Scheduler scheduler = factory.getScheduler();
            JobDetail jobDetail = JobBuilder.newJob(com.Alert.Scheduler.SLAAlertScheduler.class).usingJobData(jobDataMap).build();
            Trigger trigger = TriggerBuilder.newTrigger().withIdentity("slaAlertScheduler").withSchedule(
                    CronScheduleBuilder.cronSchedule(maps.get("slaAlertScheduler"))).startNow().build();  //For 1 min - (0 0/1 * 1/1 * ? *)  --- For 15 min (	0 0/15 * 1/1 * ? *)
            scheduler.scheduleJob(jobDetail, trigger);
            scheduler.start();
        } catch (Exception e) {
            ctx.log("There was an error scheduling the job.", e);
            //logger.error("Exception in SLAAlertListener : "+ e);
        }
    }
}
