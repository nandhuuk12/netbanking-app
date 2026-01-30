package com.myalert.biz;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang3.time.DateUtils;
import org.apache.log4j.Logger;

import com.myalert.DAOImpl.IncidentDAOImpl;
import com.myalert.DAOImpl.LoadBalanceAutoAssignmentDAOImpl;
import com.myalert.model.AssignDtlsBean;
import com.myalert.model.Incident;
import com.myalert.model.ShiftView;
import com.myalert.services.AutoTicketAssignmentService;
import com.myalert.utils.Configurations;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.Utility;

public class LoadBalancedAssignmentBizManagerImpl extends MyAlertBizConstants implements AutoTicketAssignmentService{

	private final static Logger logger = Logger.getLogger(LoadBalancedAssignmentBizManagerImpl.class);

	public ShiftView getAssigneeDetails(List<ShiftView> shiftViewList, Incident incident, boolean criticalLookup){

		List<ShiftView> filteredList;
		List<ShiftView> filteredWithServiceOfferingList = new ArrayList<>();
		List<ShiftView> filteredWithDefaultServiceOfferingList = new ArrayList<>();
		ShiftView result = null;

		try{

			filteredList= shiftViewList.stream()
					.filter(shiftView -> shiftView.getAssignmentGroup().equalsIgnoreCase(incident.getAssignedGroup()))
					.collect(Collectors.toList());

			logger.debug("Incident Id= " + incident.getNumber() +", filteredList in getAssigneeDetails " + filteredList.size() + ",criticalLookup="+criticalLookup);
			if (!filteredList.isEmpty()) {

				filteredWithServiceOfferingList = filteredList.stream()
						.map(view -> LoadBalancedAssignmentBizManagerImpl.getShiftViewBasedOnServiceOffering(view, incident))
						.filter(Objects::nonNull)
						.collect(Collectors.toList());
				logger.debug("Incident Id= " + incident.getNumber() +", filteredWithServiceOfferingList in getAssigneeDetails " + filteredWithServiceOfferingList.size() + ",criticalLookup="+criticalLookup);
			}
			if (filteredWithServiceOfferingList.size()>0){
				filteredList = filteredWithServiceOfferingList;
			}

			if (filteredWithServiceOfferingList.isEmpty()) {

				filteredWithDefaultServiceOfferingList = filteredList.stream()
						.map(LoadBalancedAssignmentBizManagerImpl::getShiftViewBasedOnDefaultServiceOffering)
						.filter(Objects::nonNull)
						.collect(Collectors.toList());

				logger.debug("Incident Id= " + incident.getNumber() +", filteredWithDefaultServiceOfferingList in getAssigneeDetails " + filteredWithDefaultServiceOfferingList.size() + ",criticalLookup="+criticalLookup);
			}

			if (filteredWithDefaultServiceOfferingList.size()>0){
				filteredList = filteredWithDefaultServiceOfferingList;
			}

			logger.debug("Incident Id= " + incident.getNumber() +", Final filteredList in getAssigneeDetails " + filteredList.size() + ",criticalLookup="+criticalLookup);

			List<ShiftView> list = new ArrayList<>();
			if(filteredList.size() > 0 && criticalLookup){

				result = filteredList.get(0);
				if(result!=null) {
					logger.debug("Incident Id= " + incident.getNumber() +", result in getAssigneeDetails " + result.getAssignee() + ",criticalLookup="+criticalLookup);
				}
			}else if (!criticalLookup){

				for(ShiftView shiftView : filteredList){

					if(shiftView.getCriticalTicketCount() == 0 && (shiftView.getLevelId()==1 || shiftView.getLevelId()==10 )){

						result = shiftView;
						break;
					}else if (shiftView.getLevelId()==1 || shiftView.getLevelId()==10){
						list.add(shiftView);
					}
				}

				if(result ==null && list.size() > 0){

					result = list.get(0);
				}

				if(result!=null) {
					logger.debug("Incident Id= " + incident.getNumber() +", result in getAssigneeDetails " + result.getAssignee() + ",criticalLookup="+criticalLookup);
				}
			}
		}catch(Exception e){

			logger.error("Exception in getAssigneeDetails method of AutoAssignmentBizManagerImpl : "+ e);
		}

		return result;
	}

	private static ShiftView getShiftViewBasedOnServiceOffering(ShiftView shiftView,Incident incident){
		if (shiftView.getServiceOffering().equalsIgnoreCase(incident.getApplication())){
			return shiftView;
		}
		return null;
	}

	private static ShiftView getShiftViewBasedOnDefaultServiceOffering(ShiftView shiftView){
		if (shiftView.getServiceOffering().equalsIgnoreCase("default")){
			return shiftView;
		}
		return null;
	}

	public ShiftView getNextAssigneeDetails(List<ShiftView> shiftViewList, Incident incident){

		List<ShiftView> filteredList;
		ShiftView result = null;
		List<ShiftView> filteredWithServiceOfferingList = new ArrayList<>();

		try{

			filteredList= shiftViewList.stream()
					.filter(shiftView -> shiftView.getAssignmentGroup().equalsIgnoreCase(incident.getAssignedGroup()))
					.collect(Collectors.toList());

			if (!filteredList.isEmpty()) {

				filteredWithServiceOfferingList = filteredList.stream()
						.map(view -> LoadBalancedAssignmentBizManagerImpl.getShiftViewBasedOnServiceOffering(view, incident))
						.filter(Objects::nonNull)
						.collect(Collectors.toList());
			}
			if (filteredWithServiceOfferingList.size()>0){
				filteredList = filteredWithServiceOfferingList;
			}

			for(ShiftView shiftView : filteredList){
				if(shiftView.getCriticalTicketCount() == 0 && !shiftView.getAssignee().equalsIgnoreCase(incident.getAssigned_to())){
					result = shiftView;
					break;
				}
			}

		}catch(Exception e){

			logger.error("Exception in getAssigneeDetails method of AutoAssignmentBizManagerImpl : "+ e);
		}

		return result;
	}


	public static void populateShiftRoasterData() {

		Map<Object, Object> shiftRoasterMap = null;
		ShiftView nextShiftView = null;
		List<ShiftView> shiftViewLst = null;
		List<AssignDtlsBean> incidentAssignLst = null;
		List<ShiftView> newShiftViewLst = new ArrayList<>(), deleteList = null;

		Map<String, String> config = null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		Map<String, ShiftView> nextShiftMap = null;
		LoadBalanceAutoAssignmentDAOImpl loadBalanceDao = new LoadBalanceAutoAssignmentDAOImpl();
		IncidentDAOImpl incidentDao = new IncidentDAOImpl();
		AssignDtlsBean incidentAssignDtls = null, assignDtlsBean = null;

		LocalDate date = null;
		DayOfWeek dow = null;

		String startDay = "",key = "",timeZone = "", dateTime = "",currentTime;

		int index = 0;
		try {

			config = Configurations.GetConfig();
			timeZone = config.get("snowTimeZone");
			dateTime = Utility.getCurrentDatetime(timeZone);
			shiftViewLst = new ArrayList<>();
			deleteList = new ArrayList<>();

			date = LocalDate.parse(dateTime, formatter);
			dow = date.getDayOfWeek();
			startDay = String.valueOf(dow.getValue());
			key = "";
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			currentTime = format.format(DateUtils.addMinutes(format.parse(dateTime),5));

			shiftRoasterMap = loadBalanceDao.fetchCurrentShift(date.toString(), currentTime, startDay);
			incidentAssignLst = incidentDao.getAssigneeIncidentDetails();
			nextShiftMap = (Map<String, ShiftView>) shiftRoasterMap.get("map");
			shiftViewLst = (List<ShiftView>) shiftRoasterMap.get("list");

			logger.debug(":::nextShiftMap::::shiftViewLst" + nextShiftMap.size() + shiftViewLst.size()
					+ incidentAssignLst.size());

			Collections.sort(incidentAssignLst);

			incidentAssignDtls = new AssignDtlsBean();

			for(Map.Entry<String, ShiftView> entry : nextShiftMap.entrySet()){

				nextShiftView = entry.getValue();

				if(shiftViewLst.isEmpty() || !shiftViewLst.contains(nextShiftView)){

					incidentAssignDtls.setAssignee(nextShiftView.getAssignee());
					incidentAssignDtls.setAssignmentGroup(nextShiftView.getAssignmentGroup());

					index = Collections.binarySearch(incidentAssignLst, incidentAssignDtls);

					if(index >= 0){

						assignDtlsBean = incidentAssignLst.get(index);
						nextShiftView.setCriticalTicketCount(Integer.parseInt(assignDtlsBean.getCriticalCount()));
						nextShiftView.setNormalTicketCount(Integer.parseInt(assignDtlsBean.getNormalTicketCount()));
						nextShiftView.setSrCount(assignDtlsBean.getService_request_count()==null?0:Integer.parseInt(assignDtlsBean.getService_request_count()));
					}
					newShiftViewLst.add(nextShiftView);
				}
			}

			for(ShiftView shiftViewBean : shiftViewLst){

				key = String.format("%s%s%s%s%s", shiftViewBean.getAssignee(), DELIMITER, shiftViewBean.getAssignmentGroup(),DELIMITER,shiftViewBean.getServiceOffering());

				if(!nextShiftMap.containsKey(key)){

					deleteList.add(shiftViewBean);
				}
			}

			loadBalanceDao.insertShiftView(newShiftViewLst, date.toString(), dateTime);

			logAndRemoveCurrentShiftDetails(loadBalanceDao,deleteList, timeZone);
		} catch (Exception e) {

			logger.error("Exception in populateShiftRoasterData method of LoadBalanceAutoAssignmentBizlmpl : "+e.getMessage());
		}

	}

	private static void logAndRemoveCurrentShiftDetails(LoadBalanceAutoAssignmentDAOImpl loadBalanceDao,List<ShiftView> deleteList,String timeZone) {

		String dateTime = "";

		try {

		    dateTime = Utility.getCurrentDatetime(timeZone);

			loadBalanceDao.insertShiftHistoryLog(deleteList,dateTime);
			loadBalanceDao.deleteCurrentShiftData(deleteList);

		} catch (Exception e) {

			logger.error("Exception in populateShiftRoasterData method of LoadBalanceAutoAssignmentBizlmpl : "+e.getStackTrace()[2].getLineNumber());
		}
	}

	@Override
	public void assignTickets() {

	}
}
