package com.myalert.utils;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.apache.log4j.Logger;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.LocalTime;
import org.joda.time.Minutes;

import com.myalert.DAOImpl.GmailAlertDAOImpl;
import com.myalert.model.DBRegion;
import com.twilio.sdk.TwilioRestClient;
import com.twilio.sdk.TwilioRestException;
import com.twilio.sdk.resource.factory.MessageFactory;
import com.twilio.sdk.resource.instance.Message;

public class Utility extends MyAlertBizConstants implements Serializable{

	private static final long serialVersionUID = 3768630916723047117L;
	private static final Logger logger = Logger.getLogger(Utility.class);

	private static final int SATURDAY = 6, SUNDAY = 7 , BUSINESS_HOURS = 10, START_BASE_HOUR = 13, END_BASE_HOUR = 23,
                             WEEKEND_DAYS = 2, MINUTES_PER_HOUR = 60, DAYS_PER_WEEK = 7;

	private static final String ZERO_5 = "0-5", SIX_10 = "6-10", ELEVEN_15 = "11-15", SIXTEEN_20 = "16-20",
								GREATER_THAN_20 = ">20";

	private static final Map<String, String> mapConfig = Configurations.GetConfig();

	String timeZone = mapConfig.get("snowTimeZone");

	 public static char[] getOTP(int len)
	    {
	        String numbers = "0123456789";

	        Random rndm_method = new Random();

	        char[] otp = new char[len];

	        for (int i = 0; i < len; i++)
	        {
	            otp[i] =numbers.charAt(rndm_method.nextInt(numbers.length()));
	        }
	        return otp;
	    }

	 public static String SendSMS(Map<String,String> maps){
			Map<String, String> map=Configurations.GetConfig();
			TwilioRestClient client = new TwilioRestClient(map.get("ACCOUNT_SID"), map.get("AUTH_TOKEN"));

			   List<NameValuePair> params = new ArrayList<>();
			   params.add(new BasicNameValuePair("To", maps.get("to_number")));
			   params.add(new BasicNameValuePair("From", map.get("from_number")));
			   params.add(new BasicNameValuePair("Body", maps.get("text")));
			   MessageFactory messageFactory = client.getAccount().getMessageFactory();
			   Message message;
			try {
				message = messageFactory.create(params);
				System.out.println(message.getSid());
			} catch (TwilioRestException e) {
				e.printStackTrace();
			}
			return null;
		}

	 public static String getCurrentDatetime() {
		 SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		    java.util.Date today = new java.util.Date();
		  return df.format(today);

	}

	 public static String getCurrentDatetime(String timeZone) {
		 SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		 df.setTimeZone(TimeZone.getTimeZone(timeZone));
		 java.util.Date today = new java.util.Date();
		 return df.format(today);

	}

	public static String getCurrentSnowQueryTime(String snowTimeZone) {
		Map<String, String> prop = Configurations.GetConfig();

		long startTime = System.currentTimeMillis();

		Calendar cal = Calendar.getInstance();
		// cal.setTimeInMillis(startTime - 100000);
		cal.setTimeInMillis(startTime);

		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		dateFormat.setTimeZone(TimeZone.getTimeZone(snowTimeZone));
		return dateFormat.format(cal.getTime());

	}

	public static int getDifferenceInMinutes(Date date1, Date date2){

		int difference = 0;

		DateTime dateTime1 = new DateTime(date1);
		DateTime dateTime2 = new DateTime(date2);

		difference = Minutes.minutesBetween(dateTime1, dateTime2).getMinutes();

		return difference;
	}

	public static int getP3MinutesDifference(Date date1, Date date2){

		int noOfDays = 0, startDayOfWeek = 0, endDayOfWeek = 0, startOffset = 0 ,
			endOffset = 0 , noOfWeeks = 0, minutesDifference = 0, remainingDays = 0, noOfWeekendDays = 0;

		Days days = null;
		DateTime dateTime1 = null,dateTime2 = null, baseStartTime1 = null, baseEndTime1 = null,
				baseStartTime2 = null, baseEndTime2 = null;

		boolean startAdjustment = false , endAdjustment = false;

		try{

			dateTime1 = new DateTime(date1);
			dateTime2 = new DateTime(date2);

			baseStartTime1 = new DateTime(date1).withHourOfDay(START_BASE_HOUR).withMinuteOfHour(0).withSecondOfMinute(0);
			baseEndTime1 = new DateTime(date1).withHourOfDay(END_BASE_HOUR).withMinuteOfHour(0).withSecondOfMinute(0);

			baseStartTime2 = new DateTime(date2).withHourOfDay(START_BASE_HOUR).withMinuteOfHour(0).withSecondOfMinute(0);
			baseEndTime2 = new DateTime(date2).withHourOfDay(END_BASE_HOUR).withMinuteOfHour(0).withSecondOfMinute(0);

			if(dateTime1.isAfter(baseEndTime1) ||
			   dateTime1.isBefore(baseStartTime1)){

				if(dateTime1.isAfter(baseEndTime1)){

					dateTime1 = baseStartTime1.plusDays(1);
				}else if(dateTime1.isBefore(baseStartTime1)){

					dateTime1 = baseStartTime1;
				}

				startAdjustment = true;
			}

			if(dateTime2.isAfter(baseEndTime2) ||
			   dateTime2.isBefore(baseStartTime2)){

				if(dateTime2.isAfter(baseEndTime2)){

					dateTime2 = baseEndTime2;

				}else if(dateTime2.isBefore(baseStartTime2)){

					dateTime2 = baseEndTime2.minusDays(1);
				}

				endAdjustment = true;
			}

			startDayOfWeek = dateTime1.dayOfWeek().get();
			endDayOfWeek = dateTime2.dayOfWeek().get();

			if(startDayOfWeek == SATURDAY || startDayOfWeek == SUNDAY){

				startOffset = getOffset(startDayOfWeek, true);
				startAdjustment = true;
			}

			if(endDayOfWeek == SATURDAY || endDayOfWeek == SUNDAY){

				endOffset = getOffset(endDayOfWeek, false);
				endAdjustment = true;
			}

			if(startOffset!=0){

				dateTime1 = dateTime1.plusDays(startOffset).withHourOfDay(START_BASE_HOUR).withMinuteOfHour(0).withSecondOfMinute(0);

			}

			if(endOffset !=0){

				dateTime2= dateTime2.plusDays(endOffset).withHourOfDay(END_BASE_HOUR).withMinuteOfHour(0).withSecondOfMinute(0);
			}

			if(dateTime2.isBefore(dateTime1)){

				dateTime2 = dateTime1;
			}

			//logger.info("Start Date : "+ dateTime1 +" end date :"+ dateTime2);

			startDayOfWeek = dateTime1.dayOfWeek().get();
			endDayOfWeek = dateTime2.dayOfWeek().get();

			days = Days.daysBetween(dateTime1.withTimeAtStartOfDay(),
	                				dateTime2.withTimeAtStartOfDay());
			noOfDays = days.getDays();

			noOfWeeks = noOfDays/DAYS_PER_WEEK;
			remainingDays = noOfDays%DAYS_PER_WEEK;
			noOfWeekendDays = noOfWeeks * WEEKEND_DAYS;

			if(noOfWeeks==0 && endDayOfWeek < startDayOfWeek){

				noOfWeekendDays = WEEKEND_DAYS;
			}

			noOfDays = noOfWeeks*DAYS_PER_WEEK - noOfWeekendDays + remainingDays;

			if(startAdjustment && endAdjustment){

				if(!dateTime1.isEqual(dateTime2)){

					noOfDays = noOfDays + 1;
				}
				minutesDifference = noOfDays*BUSINESS_HOURS*MINUTES_PER_HOUR;
			}else{
				if(!startAdjustment && endAdjustment){

					minutesDifference = noOfDays*BUSINESS_HOURS*60;
					minutesDifference  =  minutesDifference + Minutes.minutesBetween(dateTime1, baseEndTime1).getMinutes();

				}else if(!endAdjustment && startAdjustment){

					minutesDifference = noOfDays*BUSINESS_HOURS*MINUTES_PER_HOUR;
					minutesDifference  =  minutesDifference + Minutes.minutesBetween(baseStartTime2, dateTime2).getMinutes();

				}else if(!startAdjustment && !endAdjustment){

					noOfDays = noOfDays - 1;
					minutesDifference = noOfDays*BUSINESS_HOURS*MINUTES_PER_HOUR;

					minutesDifference  =  minutesDifference + Minutes.minutesBetween(dateTime1, baseEndTime1).getMinutes();
					minutesDifference  =  minutesDifference + Minutes.minutesBetween(baseStartTime2, dateTime2).getMinutes();
				}
			}

			//logger.info("Number of days : "+ noOfDays);

		}catch(Exception e){

			logger.error("Exception in getP3MinutesDifference method of Utility : "+ e);
		}

		return minutesDifference;
	}

	public static String getAgeGroup(int age) {

		String group = "";
		if (age <= 5) {

			group = ZERO_5;
		} else if (age <= 10) {

			group = SIX_10;
		} else if (age <= 15) {

			group = ELEVEN_15;
		} else if (age <= 20) {

			group = SIXTEEN_20;
		} else if (age > 20) {

			group = GREATER_THAN_20;
		}

		return group;
	}

	public static int getOffset(int dayOfweek, boolean startDate){

		int offset = 0;

		if(dayOfweek == SATURDAY){

			if(startDate){

				offset = 2;
			}else{

				offset = -1;
			}

		}else{

			if(startDate){

				offset = 1;
			}else{

				offset = -2;
			}
		}

		return offset;
	}

	/**
	 * Get DB date format in GMT
	 */

	public static String getGMTDateString(String str) throws ParseException{

		String formatDateString ="";
		SimpleDateFormat formatter = null;
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
		Date date = (Date) format.parseObject(str);

	   // date.setHours(date.getHours() + 12);
		formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss ");
		//formatter.setTimeZone(TimeZone.getTimeZone("GMT"));

		formatDateString = formatter.format(date);
		return formatDateString;


	}

	public static boolean isEqual(Object obj1, Object obj2) {
		boolean match = false;
		if (obj1 == obj2) {
			match = true;
		} else if ((obj1 != null) && (obj2 != null) && obj1.equals(obj2)) {
			match = true;
		}
		return match;
	}


	public static boolean isTimeInBetween(String startTimeStr, String endTimeStr, String currentDateTimeStr){

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat timeFormat = new SimpleDateFormat("HH:mm");
		Date currentTimepart,startTime ,endTime,currentDateTime;
		DateTime endDateTime , beginTime ;

		String currentTimeString;
		boolean inBetween = false;
		try{

			if(currentDateTimeStr !=null && startTimeStr != null && endTimeStr !=null){

				currentDateTime = format.parse(currentDateTimeStr);
				startTime = timeFormat.parse(startTimeStr);
				endTime = timeFormat.parse(endTimeStr);

				currentTimeString = timeFormat.format(currentDateTime);
				currentTimepart = timeFormat.parse(currentTimeString);

				if (endTime.before(startTime)) {

					if ((currentTimepart.after(startTime)|| currentTimepart.compareTo(startTime) == 0)) {

						endDateTime = new DateTime(endTime);
						endTime = endDateTime.plusDays(1).toDate();
					} else {

						beginTime = new DateTime(startTime);
						startTime = beginTime.minusDays(1).toDate();
					}
				}

				if (startTime != null && endTime != null
						&& ((currentTimepart.after(startTime) || currentTimepart.compareTo(startTime) == 0)
						&& (currentTimepart.before(endTime)|| currentTimepart.compareTo(endTime) == 0))) {
					inBetween = true;
				}
			}

		}catch(Exception ignored){

		}

		return inBetween;
	}

	public static boolean isDayInBetween(int startDay, int endDay, int currentDay){

		boolean match = false;
		try{

			if(currentDay >= startDay && currentDay <= endDay){

				match = true;
			}

		}catch(Exception e){

			logger.error("Exception in isDayInBetween method of Utility : "+ e);
		}

		return match;
	}

	public static String handleSpecialCharacters(String inputString){

		String result = "";
		try{

			result = inputString.replaceAll("'", "''");
			result = inputString.replaceAll("\"", "\\\\\"");
		}catch(Exception e){

			logger.error("Exception in handleSpecialCharacters method of Utility : "+ e);
		}

		return result;
	}

	public static Boolean isTodayWeekDay(){

		return !EnumSet.of(DayOfWeek.SATURDAY,DayOfWeek.SUNDAY)
				.contains(LocalDate.now(ZoneId.of(mapConfig.get("snowTimeZone")))
						.getDayOfWeek());
	}

	public static Boolean isTodaySunday(){

		return EnumSet.of(DayOfWeek.SUNDAY)
				.contains(LocalDate.now(ZoneId.of(mapConfig.get("snowTimeZone")))
						.getDayOfWeek());
	}

	public static String getCurrentTime() {
		SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
		df.setTimeZone(TimeZone.getTimeZone(mapConfig.get("snowTimeZone")));
		java.util.Date today = new java.util.Date();
		return df.format(today);

	}

	public static String getCurrentDate() {
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
		df.setTimeZone(TimeZone.getTimeZone(mapConfig.get("snowTimeZone")));
		java.util.Date today = new java.util.Date();
		return df.format(today);
	}



	public static Boolean isJobScheduledTimeFallsUnderEMEARegion(){
		LocalTime currentTime = LocalTime.parse(getCurrentTime()) ;
		//return (currentTime.isAfter(LocalTime.parse(EMEA_JOB_CHECK_START_TIME)) && currentTime.isBefore(LocalTime.parse(EMEA_JOB_CHECK_END_TIME)));
		GmailAlertDAOImpl gmailAlertDAO = new GmailAlertDAOImpl();
		return gmailAlertDAO.isRegionSpecificIntervalMatched(DBRegion.EMEA_JOB_CHECK.toString(),currentTime.toString());
	}

	public static Boolean isJobScheduledTimeFallsUnderNALARegion() {
		LocalTime currentTime = LocalTime.parse(getCurrentTime());
		//return (currentTime.isAfter(LocalTime.parse(NALA_JOB_CHECK_START_TIME)) && currentTime.isBefore(LocalTime.parse(NALA_JOB_CHECK_END_TIME)));}
		GmailAlertDAOImpl gmailAlertDAO = new GmailAlertDAOImpl();
		return gmailAlertDAO.isRegionSpecificIntervalMatched(DBRegion.NALA_JOB_CHECK.toString(), currentTime.toString());
	}
	public static Boolean isJobScheduledTimeFallsUnderAPACRegion() {
		LocalTime currentTime = LocalTime.parse(getCurrentTime());
//		return (currentTime.isAfter(LocalTime.parse(APAC_JOB_CHECK_START_TIME)) && currentTime.isBefore(LocalTime.parse(APAC_JOB_CHECK_END_TIME)));}
		GmailAlertDAOImpl gmailAlertDAO = new GmailAlertDAOImpl();
		return gmailAlertDAO.isRegionSpecificIntervalMatched(DBRegion.APAC_JOB_CHECK.toString(), currentTime.toString());
	}
	public static Boolean isJobScheduledTimeFallsUnderAPAC2Region(){
		LocalTime currentTime = LocalTime.parse(getCurrentTime()) ;
		//return (currentTime.isAfter(LocalTime.parse(APAC2_JOB_CHECK_START_TIME)) && currentTime.isBefore(LocalTime.parse(APAC2_JOB_CHECK_END_TIME)));
		GmailAlertDAOImpl gmailAlertDAO = new GmailAlertDAOImpl();
		return gmailAlertDAO.isRegionSpecificIntervalMatched(DBRegion.APAC2_JOB_CHECK.toString(),currentTime.toString());
	}

	public static Boolean isSundayJobScheduledTimeFallsUnderEMEARegion() {
		LocalTime currentTime = LocalTime.parse(getCurrentTime());
		//return (currentTime.isAfter(LocalTime.parse(EMEA_SUN_JOB_CHECK_START_TIME)) && currentTime.isBefore(LocalTime.parse(EMEA_SUN_JOB_CHECK_END_TIME)));	}
		GmailAlertDAOImpl gmailAlertDAO = new GmailAlertDAOImpl();
		return gmailAlertDAO.isRegionSpecificIntervalMatched(DBRegion.EMEA_SUN_JOB_CHECK.toString(), currentTime.toString());
	}

	public static Properties loadProperty(String fullpathFileName) {
		String configPath = "";

		Properties prop = new Properties();

		try {
			InputStream input = null;

			input = new FileInputStream(fullpathFileName);
			prop.load(input);

		} catch (Exception e) {
			logger.error("exception while loading file loadProperty"+e);
		}
		return prop;

	}

	public static String get48HoursSubstractedDate(){
		Instant instant = Instant.now ();
		ZoneId zoneId = ZoneId.of (mapConfig.get("snowTimeZone"));
		ZonedDateTime zdt = ZonedDateTime.ofInstant ( instant , zoneId );
		ZonedDateTime reducedTime = zdt.minus ( 48, ChronoUnit.HOURS );
		return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(reducedTime);
	}

	public static boolean isTimeDiffAllowedToTriggerNotification(String loggedTime)  throws ParseException{
		String timeZone = mapConfig.get("snowTimeZone");
		String timeInterval = mapConfig.get("GchatTimeInterval");

		String currentTime = getCurrentDatetime(timeZone);
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date d1 = format.parse(loggedTime);
		Date d2 = format.parse(currentTime);
		long difference_In_Time
				= d2.getTime() - d1.getTime();
		long difference_In_Minutes = TimeUnit.MILLISECONDS.toMinutes(difference_In_Time);
		return difference_In_Minutes <= Long.parseLong(timeInterval);
	}

	public static String getConfig(String name){
		Map <String,String> mapConfig = Configurations.GetConfig();
		return mapConfig.get(name);
	}

	public static String getDateStringFromUTC(String utcDateString,String timeZone) throws ParseException {
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		Date date = df.parse(utcDateString);
		DateFormat dfr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		dfr.setTimeZone(TimeZone.getTimeZone(timeZone));
		return  dfr.format(date);
	}

}
