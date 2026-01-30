package com.myalert.utils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;


public class ServiceNowClient {

	public static void main(String args[]){

		try{

			/*FileInputStream in = new FileInputStream(args[0]);
			Properties prop = new Properties();
			prop.load(in);
			in.close();

			String snowHost = prop.getProperty("snow_host");
			String snowUsr = prop.getProperty("snow_usr");
			String snowPwd = prop.getProperty("snow_pwd");
			String snowGetUrl = prop.getProperty("snow_url_get");

			ServiceNow snow = new ServiceNow();

			List<Incident> incidents = snow.getSnowIncidents(snowHost, snowUsr, snowPwd,
						snowGetUrl
								+ "?sysparm_display_value=true&sysparm_fields=number,sys_updated_on,incident_state,caller_id,assignment_group,"
								+ "cmdb_ci,priority,severity,description,opened_at,short_description,description,company,location,sys_id,correlation_id",
						args[0],"");

			for (Incident incident : incidents) {

			}
			*/

			/*List<SLAAlertBean> alertBeanList = new ArrayList<SLAAlertBean>();

			SLAAlertBean slaAlertBean1 = new SLAAlertBean();
			slaAlertBean1.setAssignmentGroup("ACN-L2-SAP-APO-EM");
			slaAlertBean1.setStartMinutes(60);
			slaAlertBean1.setEndMinutes(120);
			slaAlertBean1.setPriority("P2");

			SLAAlertBean slaAlertBean2 = new SLAAlertBean();
			slaAlertBean2.setAssignmentGroup("ACN-L2-SAP-APO-EM");
			slaAlertBean2.setStartMinutes(121);
			slaAlertBean2.setEndMinutes(180);
			slaAlertBean2.setPriority("P2");

			SLAAlertBean slaAlertBean3 = new SLAAlertBean();
			slaAlertBean3.setAssignmentGroup("ACN-L2-SAP-APO-EM");
			slaAlertBean3.setStartMinutes(181);
			slaAlertBean3.setEndMinutes(240);
			slaAlertBean3.setPriority("P2");

			SLAAlertBean slaAlertBean4 = new SLAAlertBean();
			slaAlertBean4.setAssignmentGroup("ACN-L2-SAP-APO-EM");
			slaAlertBean4.setStartMinutes(241);
			slaAlertBean4.setEndMinutes(300);
			slaAlertBean4.setPriority("P2");

			SLAAlertBean slaAlertBean5 = new SLAAlertBean();
			slaAlertBean5.setAssignmentGroup("ACN-L2-SAP-APO-EM");
			slaAlertBean5.setStartMinutes(301);
			slaAlertBean5.setEndMinutes(360);
			slaAlertBean5.setPriority("P2");

			SLAAlertBean slaAlertBean6 = new SLAAlertBean();
			slaAlertBean6.setAssignmentGroup("ACN-L2-SAP-APO-EM");
			slaAlertBean6.setStartMinutes(361);
			slaAlertBean6.setEndMinutes(420);
			slaAlertBean6.setPriority("P1");

			SLAAlertBean slaAlertBean7 = new SLAAlertBean();
			slaAlertBean7.setAssignmentGroup("ACN-L2-SAP-APO-EM");
			slaAlertBean7.setStartMinutes(421);
			slaAlertBean7.setEndMinutes(480);
			slaAlertBean7.setPriority("P1");

			SLAAlertBean slaAlertBean8 = new SLAAlertBean();
			slaAlertBean8.setAssignmentGroup("ACN-L2-SAP-APO-EM");
			slaAlertBean8.setStartMinutes(481);
			slaAlertBean8.setEndMinutes(540);
			slaAlertBean8.setPriority("P2");

			alertBeanList.add(slaAlertBean6);
			alertBeanList.add(slaAlertBean4);
			alertBeanList.add(slaAlertBean7);
			alertBeanList.add(slaAlertBean2);
			alertBeanList.add(slaAlertBean8);
			alertBeanList.add(slaAlertBean5);
			alertBeanList.add(slaAlertBean1);
			alertBeanList.add(slaAlertBean3);

			Collections.sort(alertBeanList);

			SLAAlertBean slaAlertBean9 = new SLAAlertBean();
			slaAlertBean9.setAssignmentGroup("ACN-L2-SAP-APO-EM");
			slaAlertBean9.setPriority("P1");
			slaAlertBean9.setStartMinutes(421);

			int index = Collections.binarySearch(alertBeanList, slaAlertBean9);*/

			//System.out.println("Search index : "+ index);

			String date2="2018-04-20 09:32:09";

			DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

			Date date3 = dateFormat.parse(date2);

			Date date = dateFormat.parse(Utility.getCurrentDatetime("GMT"));

			/*int difference = Utility.getDateDifference(date3, date);

			System.out.println("date3: "+date+" difference : "+difference);*/

		/*	SLAAlertDAOImpl slaAlertDAOImpl = new SLAAlertDAOImpl();
			SLAAlertBean slaAlertBean = null, resultAlertBean = null;
			SLAAlertStautsBean alertStatusBean = null;

			List<Incident> incidentList = slaAlertDAOImpl.getIncidentList();
			Map<Object,Object> resultMap = null;
			Map<String,List<SLAAlertBean>> configMap = null;

			List<SLAAlertBean> alertList = null, alertListByKey =  null;
			List<SLAAlertStautsBean> alertStatusList = null;

			String key = "", currentTime = "";

			Date currentDate = null, ticketCreatedDate = null;

			DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

			int timeDifference = 0, index = 0, statusIndex = 0;

			if(incidentList.size() > 0){

				resultMap = slaAlertDAOImpl.getSLAAlertConfig();

				if(resultMap.containsKey("list")){

					alertList = (List)resultMap.get("list");
				}

				if(resultMap.containsKey("map")){

					configMap = (Map)resultMap.get("map");
				}

				Collections.sort(alertList);

				for(Incident incidentBean : incidentList){

					slaAlertBean = new SLAAlertBean();
					slaAlertBean.setAssignmentGroup(incidentBean.getAssignedGroup());
					slaAlertBean.setPriority(incidentBean.getPriority());

					currentTime  = Utility.getCurrentDatetime("GMT");
					currentDate = dateFormat.parse(currentTime);

					ticketCreatedDate = dateFormat.parse(incidentBean.getOpened_at());

					timeDifference = Utility.getDateDifference(ticketCreatedDate, currentDate);

					if(timeDifference > 15){

						ticketCreatedDate =  dateFormat.parse(incidentBean.getLogged_at());
						timeDifference = Utility.getDateDifference(ticketCreatedDate, currentDate);
					}

					slaAlertBean.setStartMinutes(timeDifference);

					index = Collections.binarySearch(alertList, slaAlertBean);

					resultAlertBean = alertList.get(index);

					key = resultAlertBean.getAssignmentGroup()+"_"+resultAlertBean.getPriority()+"_"+resultAlertBean.getAlertId();

					alertListByKey  = configMap.get(key);

					for(SLAAlertBean alertBean : alertListByKey){

						alertStatusList = slaAlertDAOImpl.getSLAAlertStatus(incidentBean.getNumber(),alertBean.getAlertId());

						if(alertStatusList.size() > 0){

							Collections.sort(alertStatusList);
							alertStatusBean = new SLAAlertStautsBean();
							alertStatusBean.setIncidentNo(incidentBean.getNumber());
							alertStatusBean.setAlertId(alertBean.getAlertId());
							alertStatusBean.setCallNumber(alertBean.getCallNumber());
							statusIndex = Collections.binarySearch(alertStatusList, alertStatusBean);

							if(statusIndex < 0){

							}

						}else{


						}
					}
				}


			}*/

		}catch(Exception e){

			System.out.println("Exception : "+ e);
		}

	}
}
