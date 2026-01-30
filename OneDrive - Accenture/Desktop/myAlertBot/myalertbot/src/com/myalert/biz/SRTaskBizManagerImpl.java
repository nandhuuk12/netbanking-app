package com.myalert.biz;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Strings;
import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.BASDAssignmentGroupReplacementDAOImpl;
import com.myalert.DAOImpl.SRTaskDAOImpl;
import com.myalert.model.ResourceData;
import com.myalert.model.SCTask;
import com.myalert.model.ServiceRequestAssignmentStatus;
import com.myalert.model.ShiftView;
import com.myalert.utils.Configurations;
import com.myalert.utils.MyAlertDBConstants;
import com.myalert.utils.ServiceNow;
import com.myalert.utils.ServiceNowIntegrator;
import com.myalert.utils.Utility;

public class SRTaskBizManagerImpl extends com.myalert.utils.MyAlertBizConstants {

	private final static Logger logger = LoggerFactory.getLogger(SRTaskBizManagerImpl.class);


	private static final List<ServiceRequestAssignmentStatus> mappingStatusList = new ArrayList<>();


	private static final Map <String,String> mapConfig = Configurations.GetConfig();
	private static String status = "";
	private static int statusCode = 0;

	public static void processSRTask() {
		ServiceNow serviceNow = new ServiceNow();
		String snowHost, snowUsr, snowPwd, snowGetUrl, timeZone;
		Map<String, String> mapConfig;
		mapConfig = Configurations.GetConfig();
		List<SCTask> srList;
		List<SCTask> updateList = new ArrayList<>();


		SRTaskDAOImpl srTaskDAOImpl = new SRTaskDAOImpl();

		/* ServiceNow Integration changes start */
		snowHost = mapConfig.get("snow_mulesoft_host");
		snowUsr = mapConfig.get("snowUser");
		snowPwd = mapConfig.get("snowPwd");
		snowGetUrl = mapConfig.get("snow_mulesoft_generic_url");
		timeZone = mapConfig.get("snowTimeZone");
		try {

			srList = serviceNow.getSRTask(snowHost, snowUsr, snowPwd, snowGetUrl, timeZone);
			List<SCTask> taskList = SRTaskDAOImpl.getServiceRequestTaskDetails();

			if (srList.size()>0){
				srList.forEach(snowSR -> {
					if (taskList.size()>0){
						for (SCTask scTask:taskList){
							if(scTask.getNumber().equalsIgnoreCase(snowSR.getNumber())){
								updateList.add(snowSR);
								break;
							}
						}

					}
				});
				if (updateList.size()>0) {
					srList.removeIf(x -> updateList.stream().anyMatch(y -> y.getNumber().equals(x.getNumber())));
				}
			}

			if (updateList.size()>0){
				StringBuffer scRequest = new StringBuffer();
				updateList.forEach(request -> scRequest.append("'").append(request.getNumber()).append("',"));
				List<SCTask> tasks = SRTaskDAOImpl.getServiceRequestTasks(scRequest.substring(0,scRequest.lastIndexOf(",")));
				srTaskDAOImpl.updateServiceRequest(updateList,tasks,timeZone);
			}

			if (srList.size() > 0) {
				srTaskDAOImpl.insertSRTaskData(srList);
			}
		} catch (IOException e) {
			logger.error("Error in get SR Task in Service now " + e.getMessage());
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			logger.error("Error in get SR Task in Service now ParseException " + e.getMessage());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			logger.error("Error in get SR Task in Service now Exception " + e.getMessage());
		}

	}

	public static void autoAssignServiceRequest() {
		List<ShiftView> shiftViewList = null;
		List<ShiftView> incrementalShiftView = new ArrayList<>();

		try {

			AutoAssignmentDAOImpl autoAssignmentDAO = new AutoAssignmentDAOImpl();
			Map<String, List<ShiftView>> shiftViewMap = autoAssignmentDAO.getShiftView();

			if (shiftViewMap.containsKey(MyAlertDBConstants.SERVICE_REQUEST_LIST)) {
				shiftViewList = shiftViewMap.get(MyAlertDBConstants.SERVICE_REQUEST_LIST);
			}

			List<SCTask> unAssignedServiceRequests = autoAssignmentDAO.getUnAssignedServiceRequests();

			if ((unAssignedServiceRequests!=null && unAssignedServiceRequests.size() > 0)
					&& (shiftViewList!=null && shiftViewList.size()>0)) {

				List<ShiftView> finalShiftViewList = shiftViewList;

				unAssignedServiceRequests.forEach(serviceRequest -> {
					List<ShiftView> shiftLists = new ArrayList<>();
					List<ShiftView> serviceOfferingShiftList = new ArrayList<>();

					if (serviceRequest.getAssignmentGroup().equalsIgnoreCase(REPLACEMENT_ASSIGNMENT_GROUP)) {
						BASDAssignmentGroupReplacementDAOImpl basdAssignmentGroupReplacementDAO = new BASDAssignmentGroupReplacementDAOImpl();
						String newAssignmentGroup = basdAssignmentGroupReplacementDAO.getReplacementAssignmentGroup(serviceRequest.getService_offering(),serviceRequest.getAssignmentGroup());
						if (!Strings.isNullOrEmpty(newAssignmentGroup)){
							serviceRequest.setAssignmentGroup(newAssignmentGroup);
							serviceRequest.setBASDAssignmentGroup(true);
						}
					}
					finalShiftViewList.forEach(shift ->{
						if (shift.getAssignmentGroup().equalsIgnoreCase(serviceRequest.getAssignmentGroup())){
							shiftLists.add(shift);
						}
					});

					if (shiftLists.size()>0){
						shiftLists.forEach(soShift->{
							if (serviceRequest.getService_offering().equalsIgnoreCase(soShift.getServiceOffering())){
								serviceOfferingShiftList.add(soShift);
							}
						});
					}

					List<ShiftView> sList = serviceOfferingShiftList.size()>0?serviceOfferingShiftList:shiftLists;

					if (sList.size()>0){
						ShiftView shiftView = Collections.min(sList,Comparator.comparing(ShiftView::getSrCount));
						ServiceNowIntegrator serviceNowIntegrator = new ServiceNowIntegrator();
						Optional<String> optionalResourceName;

						List<ResourceData> resourceDataList = Configurations.getResourceDetails();
						optionalResourceName = resourceDataList.stream()
								.filter(resourceData -> resourceData.getResourceName().equalsIgnoreCase(shiftView.getAssignee()))
								.map(ResourceData::getResourceId)
								.findFirst();

						try {
							if (optionalResourceName.isPresent()) {

								if (!serviceRequest.isBASDAssignmentGroup()) {
									statusCode = serviceNowIntegrator.assignServiceRequest(mapConfig.get("snow_mulesoft_task_update_host"),
											mapConfig.get("snowUser"),
											mapConfig.get("snowPwd"),
											mapConfig.get("snow_mulesoft_task_update"),
											optionalResourceName.get(),
											serviceRequest.getNumber());
								}else {
									statusCode = serviceNowIntegrator.changeAssignmentGroupAndAssignServiceRequest(mapConfig.get("snow_mulesoft_task_update_host"),
											mapConfig.get("snowUser"),
											mapConfig.get("snowPwd"),
											mapConfig.get("snow_mulesoft_task_update"),
											optionalResourceName.get(),
											serviceRequest.getNumber(),
											serviceRequest.getAssignmentGroup());

									if (statusCode == HttpStatus.SC_OK){
										SRTaskDAOImpl srTaskDAO = new SRTaskDAOImpl();
										srTaskDAO.insertSRGroupReplacementLog(serviceRequest.getNumber(),REPLACEMENT_ASSIGNMENT_GROUP,serviceRequest.getAssignmentGroup());
									}
								}
							} else {
								status = "RESOURCE ID OR NAME ABSENT";
							}

						} catch (Exception e) {
							logger.error("Exception in assign service Tickets method of assignRequests :" + Arrays.toString(e.getStackTrace()));
						}
						if (statusCode == SUCCESS_CODE) {
							status = SUCCESS;
							shiftView.setSrCount(shiftView.getSrCount()+1);
							incrementalShiftView.add(shiftView);
						} else {
							status = FAILED;
						}
						ServiceRequestAssignmentStatus assignmentStatus = new ServiceRequestAssignmentStatus();
						if (optionalResourceName.isPresent()) {
							populateAssignmentStatus(serviceRequest, assignmentStatus, optionalResourceName.get(), status, mapConfig.get("snowTimeZone"));
						} else {
							populateAssignmentStatus(serviceRequest, assignmentStatus, null, status, mapConfig.get("snowTimeZone"));
						}
						mappingStatusList.add(assignmentStatus);
					}
				});
			}

			if (incrementalShiftView.size()>0){
				AutoAssignmentDAOImpl.updateShiftSRTicketCount(incrementalShiftView);
			}

			if (mappingStatusList.size() > 0) {
				autoAssignmentDAO.insertAssignmentStatusForServiceRequest(mappingStatusList);
				mappingStatusList.clear();
			}
		}catch (Exception e){
			logger.error("Exception in assigning SR requests method of SR Task BizManager :"+ Arrays.toString(e.getStackTrace()));
		}
	}

	private static void populateAssignmentStatus(SCTask scTask, ServiceRequestAssignmentStatus assignmentMappingStatus, String assignee, String status, String timeZone){

		String currentTime;

		try{
			assignmentMappingStatus.setTaskNumber(scTask.getNumber());
			assignmentMappingStatus.setAssignmentGroup(scTask.getAssignmentGroup());
			assignmentMappingStatus.setAssignee(assignee);
			assignmentMappingStatus.setAssignmentStatus(status);
			assignmentMappingStatus.setPriority(scTask.getPriority());
			assignmentMappingStatus.setRequestItem(scTask.getParent());
			currentTime = Utility.getCurrentDatetime(timeZone);
			assignmentMappingStatus.setCreatedTime(currentTime);
		}catch(Exception e){

			logger.error("Exception in populateAssignmentStatus method of AutoTicketAssignmentService : "+e.getStackTrace()[2].getLineNumber());
		}

	}

	public static void processServiceRequestReAssignments(){

		ServiceNow serviceNow = new ServiceNow();

		List<SCTask> openSRList;
		final List<SCTask> reAssignedList = new ArrayList<>();
		List<String> openSRListFromServiceNow;

		StringBuffer serviceRequestBuffer = new StringBuffer();

		Map<String, String> mapConfig;

		String snowHost,snowUsr,snowPwd,snowGetUrl;

		try{

			mapConfig = Configurations.GetConfig();

			snowHost = mapConfig.get("snow_mulesoft_host");
			snowUsr = mapConfig.get("snowUser");
			snowPwd = mapConfig.get("snowPwd");
			snowGetUrl = mapConfig.get("snow_mulesoft_generic_url");

			openSRListFromServiceNow = serviceNow.getOpenServiceRequests(snowHost, snowUsr, snowPwd, snowGetUrl);

			openSRList = SRTaskDAOImpl.getOpenServiceRequests();

			if (!openSRList.isEmpty()) {

				openSRList.forEach(sr -> {
					if (!isNumberPresent(sr.getNumber(),openSRListFromServiceNow)){
						serviceRequestBuffer.append("'").append(sr.getNumber()).append("',");
						reAssignedList.add(sr);
					}
				});

			}
			if(serviceRequestBuffer.length() > 0){
				SRTaskDAOImpl.updateSRReAssignmentList(serviceRequestBuffer.toString().substring(0,serviceRequestBuffer.toString().lastIndexOf(",")));
			}

			if(reAssignedList.size() > 0){
				AutoAssignmentDAOImpl.updateSRTicketCount(reAssignedList,false);
			}
		}catch(Exception e){
			logger.error("Exception in updateReAssignmentList method of SRTaskBizManager : "+ e);
		}
	}

	private static boolean isNumberPresent(String sr,List<String> openSRFromSnow){
		return openSRFromSnow.stream()
				.anyMatch(openSR -> openSR.equalsIgnoreCase(sr));
	}

}
