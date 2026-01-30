package com.myalert.biz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.ApplicationClassifierDAOImpl;
import com.myalert.DAOImpl.ResourceDAOImpl;
import com.myalert.model.AssigneePredictionResponse;
import com.myalert.model.Incident;
import com.myalert.model.ResourceVO;
import com.myalert.utils.Configurations;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.Utility;


public class ApplicationClassifierBizManagerImpl extends MyAlertBizConstants{

	private final static Logger logger = LoggerFactory.getLogger(ApplicationClassifierBizManagerImpl.class);

	public void classifyApplication(){

		CloseableHttpResponse response = null;
		JSONObject jsonOutput = null;
		ApplicationClassifierDAOImpl applicatonDAOImpl = null;
		ResourceDAOImpl resourceDAOImpl = null;
		AssigneePredictionResponse applicationClassifierResponse = null;
		Map <String,String> mapConfig = null;
		List<Incident> incidentList = null;
		List<ResourceVO> resourceList = null;
		List<AssigneePredictionResponse> responseList = null;

		ResourceVO resourceVO = null;
		double confidence = 0, maxConfidence = 0.5;
		String timeZone = "", currentTime,responseBody = "",assigneeMLUrl="";

		int searchIndex = 0;

		try{

			applicatonDAOImpl = new ApplicationClassifierDAOImpl();
			resourceDAOImpl = new ResourceDAOImpl();
			responseList = new ArrayList<>();
			mapConfig = Configurations.GetConfig();
			timeZone  = mapConfig.get("snowTimeZone");
			assigneeMLUrl = mapConfig.get("assigneeMLUrl");

			currentTime = Utility.getCurrentDatetime(timeZone);

			resourceList = resourceDAOImpl.getResourceDetails();

			Collections.sort(resourceList);

			incidentList = applicatonDAOImpl.getUnClassifiedIncidents();
			resourceVO = new ResourceVO();

			for(Incident incident : incidentList){

				try{

					response = getMLData(incident.getShort_description(), assigneeMLUrl,incident.getAssignedGroup());
					responseBody = EntityUtils.toString(response.getEntity());
					jsonOutput = new JSONObject(responseBody);
					logger.info("json output from ML :  " + jsonOutput.toString());

					applicationClassifierResponse = new AssigneePredictionResponse();
					applicationClassifierResponse.setIncidentNumber(incident.getNumber());
					applicationClassifierResponse.setAssignmentGroup(incident.getAssignedGroup());
					applicationClassifierResponse.setPriority(incident.getPriority());
					applicationClassifierResponse.setAssignee(jsonOutput.getString("assigneeVal"));
					applicationClassifierResponse.setConfidence(jsonOutput.getString("confidence"));
					applicationClassifierResponse.setCreatedTime(currentTime);
					applicationClassifierResponse.setLastUpdatedTime(currentTime);

					if (applicationClassifierResponse.getConfidence()!= null) {

						confidence = Double.parseDouble(applicationClassifierResponse.getConfidence());
					}

					if (confidence >= maxConfidence) {

						resourceVO.setResourceName(applicationClassifierResponse.getAssignee());
						searchIndex = Collections.binarySearch(resourceList, resourceVO);

						if(searchIndex >=0 ){

							incident.setApplication(resourceList.get(searchIndex).getApplication());
						}else{

							incident.setApplication(DEFAULT);
						}
					}else{

						incident.setApplication(DEFAULT);
					}

					responseList.add(applicationClassifierResponse);

				}catch(Exception ie){

					logger.error("Exception while classifying application : "+ ie);
					incident.setApplication(DEFAULT);
				}

			}

			applicatonDAOImpl.updateApplicationInfo(incidentList, currentTime);

			if(responseList.size() > 0){

				applicatonDAOImpl.insertPredictionStatus(responseList);
			}
		}catch(Exception e){

			logger.error("Exception in classifyApplication method of ApplicationClassifierBizManagerImpl : "+ e);
		}
	}

	private CloseableHttpResponse getMLData(String ticketDescription,String mLServiceUrl,String assignmentGrp) throws Exception{

		CloseableHttpClient httpclient = null;
		HttpPost httpPost = null;
		CloseableHttpResponse response = null;

		StringEntity inputEntity= null;

		try{

			httpclient = HttpClients.createDefault();
			inputEntity = new StringEntity("{\"ticketDesc\":\""+ticketDescription+"\",\"assignmentGrp\":\""+assignmentGrp+"\"}");
			httpPost = new HttpPost(mLServiceUrl);
			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");

			httpPost.setEntity(inputEntity);

			response = httpclient.execute(httpPost);

		}catch(Exception e){

			logger.error("Exception in getMLData of ApplicationClassifierBizManagerImpl : "+ e);
			throw new Exception("Exception in getMLData of ApplicationClassifierBizManagerImpl : "+ e);
		}
		return response;
	}
}
