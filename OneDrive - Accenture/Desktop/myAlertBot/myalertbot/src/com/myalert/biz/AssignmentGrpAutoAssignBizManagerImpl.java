package com.myalert.biz;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.log4j.Logger;
import org.json.JSONObject;
import org.springframework.http.HttpHeaders;

import com.myalert.DAOImpl.AssignmentGrpAssignmentDAOImpl;
import com.myalert.model.AutoAssignmentGroupResponse;
import com.myalert.model.Incident;
import com.myalert.utils.Configurations;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.ServiceNowIntegrator;
import com.myalert.utils.Utility;


public class AssignmentGrpAutoAssignBizManagerImpl extends MyAlertBizConstants{

private final static Logger logger = Logger.getLogger(AutoAssignmentBizManagerImpl.class);


	public AutoAssignmentGroupResponse autoAssignAssignmentGrp(String serviceNowUpdateFlag,List<Incident> newIncidents) {

		CloseableHttpResponse response;
		HttpHeaders headers = null;
		JSONObject jsonOutput;
		ServiceNowIntegrator serviceNowIntegrator;
		AutoAssignmentGroupResponse autoAssignmentGroupResponse = null;
		AssignmentGrpAssignmentDAOImpl assignmentGrpAssignmentDAOImpl;

		List<AutoAssignmentGroupResponse> responseList, successList;
		double confidence = 0, maxConfidence = .85;
		int statusCode;

		Map <String,String> mapConfig;
		String snowHost,snowUsr,snowPwd,snowUrl, timeZone, currentTime,responseBody,assignmentGrpMLUrl, shortDescription = "";

		try {

			logger.info("Inside Assignment group auto assignment");
			mapConfig = Configurations.GetConfig();

			snowHost = mapConfig.get("snow_mulesoft_incident_host");
			snowUsr = mapConfig.get("snowUser");
			snowPwd = mapConfig.get("snowPwd");
			snowUrl = mapConfig.get("snow_mulesoft_incident_update");
			timeZone  = mapConfig.get("snowTimeZone");
			assignmentGrpMLUrl = mapConfig.get("assignmentGrpMLUrl");
			if(mapConfig.get("maxMLConfidence") !=null){

				maxConfidence = Double.parseDouble(mapConfig.get("maxMLConfidence"));
			}

			assignmentGrpAssignmentDAOImpl = new AssignmentGrpAssignmentDAOImpl();
			responseList = new ArrayList<>();
			successList = new ArrayList<>();

			currentTime = Utility.getCurrentDatetime(timeZone);
			if (newIncidents!= null && newIncidents.size()>0) {
				for (Incident incident : newIncidents) {

					if(incident.getShort_description() !=null && !incident.getShort_description().trim().isEmpty()){

						shortDescription = Utility.handleSpecialCharacters(incident.getShort_description());
						response = getMLData(shortDescription, assignmentGrpMLUrl, headers);
						responseBody = EntityUtils.toString(response.getEntity());
						jsonOutput = new JSONObject(responseBody);
						logger.info("json output from ML :  " + jsonOutput.toString());

						autoAssignmentGroupResponse = new AutoAssignmentGroupResponse();
						autoAssignmentGroupResponse.setIncidentNumber(incident.getNumber());
						autoAssignmentGroupResponse.setPriority(incident.getPriority());
						autoAssignmentGroupResponse.setAssignmentGroup(jsonOutput.getString("assignmentGroupVal"));
						autoAssignmentGroupResponse.setConfidence(jsonOutput.getString("confidence"));
						autoAssignmentGroupResponse.setCreatedTime(currentTime);
						autoAssignmentGroupResponse.setLastUpdatedTime(currentTime);

						if (autoAssignmentGroupResponse.getConfidence() != null) {

							confidence = Double.parseDouble(autoAssignmentGroupResponse.getConfidence());
						}
						if (autoAssignmentGroupResponse.getAssignmentGroup()!=null && !autoAssignmentGroupResponse.getAssignmentGroup().equalsIgnoreCase(SAP_BASD_ASSIGNMENT_GROUP)) {
							if (confidence >= maxConfidence && serviceNowUpdateFlag.equalsIgnoreCase(YES) && autoAssignmentGroupResponse.getAssignmentGroup() != null &&
									!autoAssignmentGroupResponse.getAssignmentGroup().equalsIgnoreCase(incident.getAssignedGroup())) {

								serviceNowIntegrator = new ServiceNowIntegrator();
								statusCode = serviceNowIntegrator.assignPredictedAssignmentGroup(snowHost, snowUsr, snowPwd, snowUrl, incident.getNumber(),
										autoAssignmentGroupResponse.getAssignmentGroup());

								if (statusCode == SUCCESS_CODE) {

									autoAssignmentGroupResponse.setAssignmentStatus(SUCCESS);
									successList.add(autoAssignmentGroupResponse);
								} else {

									autoAssignmentGroupResponse.setAssignmentStatus(FAILED);
								}
							} else {

								autoAssignmentGroupResponse.setAssignmentStatus(NOT_INITIATED);
							}
						}

						responseList.add(autoAssignmentGroupResponse);
					}
				}
			}

			if(responseList.size() > 0){

				assignmentGrpAssignmentDAOImpl.insertAssignmentStatus(responseList);
			}

			if(successList.size() > 0){

				assignmentGrpAssignmentDAOImpl.updateAssignmentGroup(successList);
			}

		} catch (Exception e) {

			logger.error("Exception in autoAssignAssignmentGrp method of  AssignmentGrpAutoAssignBizManagerImpl : " + e);
		}
		return autoAssignmentGroupResponse;

	}

	public CloseableHttpResponse getMLData(String ticketDescription,String mLServiceUrl,HttpHeaders headers){

		CloseableHttpClient httpclient = null;
		HttpPost httpPost = null;
		CloseableHttpResponse response = null;

		StringEntity inputEntity= null;

		try{

			httpclient = HttpClients.createDefault();
			inputEntity = new StringEntity("{\"ticketDesc\":\""+ticketDescription+"\"}");
			httpPost = new HttpPost(mLServiceUrl);
			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");

			httpPost.setEntity(inputEntity);

			response = httpclient.execute(httpPost);

		}catch(Exception e){

			logger.error("Exception : "+ e);
		}
		return response;
	}



}
