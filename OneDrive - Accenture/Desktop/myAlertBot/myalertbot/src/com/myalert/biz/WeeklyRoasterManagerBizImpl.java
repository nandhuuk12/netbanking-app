
package com.myalert.biz;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;

import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.CallAlertDAOImpl;
import com.myalert.DAOImpl.SLAAlertDAOImpl;
import com.myalert.model.AssignmentMappingRouterBean;
import com.myalert.model.CallAlertRouterBean;
import com.myalert.model.SLAAlertRouterBean;
import com.myalert.model.SLAResponseAlertRouterBean;
import com.myalert.model.ShiftRoasterBean;

public class WeeklyRoasterManagerBizImpl {

    private final static Logger logger = Logger.getLogger(WeeklyRoasterManagerBizImpl.class);

    private CallAlertDAOImpl callAlertDAOImpl = new CallAlertDAOImpl();
    private AutoAssignmentDAOImpl autoAssignmentDAOImpl = new AutoAssignmentDAOImpl();
    private SLAAlertDAOImpl slaAlertDAOImpl = new SLAAlertDAOImpl();

    private final static String DELIMITER = "_", LIST_NAME = "list", MAP_NAME = "map";


    @SuppressWarnings("unchecked")
    public void updateCallAlertConfig() throws ParseException {

        List<CallAlertRouterBean> nextWeekAlertList = new ArrayList<>();
        List<CallAlertRouterBean> secondNextWeekAlertList = new ArrayList<>();

        String currentWeekStartDate = getCurrentWeekStartDate();
        String currentWeekEndDate = getCurrentWeekEndDate();
        String nextWeekStartDate = getNextWeekStartDate();
        String nextWeekEndDate = getNextWeekEndDate();
        String secondNextWeekStartDate = getSecondNextWeekStartDate();
        String secondNextWeekEndDate = getSecondNextWeekEndDate();

        int index = 0;
        List<CallAlertRouterBean> currentWeekCallAlertBeanList=new ArrayList<>();
        List<CallAlertRouterBean> nextWeekCallAlertBeanList=new ArrayList<>();
        List<CallAlertRouterBean> secondNextWeekCallAlertBeanList=new ArrayList<>();


        Map<Object, Object> callAlertMap = callAlertDAOImpl.getCallAlertConfigForWeekRoaster(currentWeekStartDate, currentWeekEndDate,nextWeekStartDate, nextWeekEndDate,secondNextWeekStartDate, secondNextWeekEndDate);

        if(callAlertMap.containsKey("currentWeek")){
            currentWeekCallAlertBeanList= (List<CallAlertRouterBean>) callAlertMap.get("currentWeek");
        }
        if(callAlertMap.containsKey("nextWeek")){
            nextWeekCallAlertBeanList= (List<CallAlertRouterBean>) callAlertMap.get("nextWeek");
        }
        if(callAlertMap.containsKey("secondNextWeek")){
            secondNextWeekCallAlertBeanList= (List<CallAlertRouterBean>) callAlertMap.get("secondNextWeek");
        }

        CallAlertRouterBean callAlertBean = new CallAlertRouterBean();
        if (nextWeekCallAlertBeanList.size() > 0) {
            Collections.sort(nextWeekCallAlertBeanList);

            if (currentWeekCallAlertBeanList.size() > 0) {
                Collections.sort(currentWeekCallAlertBeanList);
                for (CallAlertRouterBean alertBean : currentWeekCallAlertBeanList) {
                    callAlertBean.setAssignmentGroup(alertBean.getAssignmentGroup());
                    callAlertBean.setWeekStartDate(nextWeekStartDate);
                    callAlertBean.setWeekEndDate(nextWeekEndDate);
                    callAlertBean.setPriority(alertBean.getPriority());
                    index = Collections.binarySearch(nextWeekCallAlertBeanList, callAlertBean);
                    if (index < 0) {
                        nextWeekAlertList.add(alertBean);
                    }
                }
            }
        } else {
            if (null != currentWeekCallAlertBeanList) {
                nextWeekAlertList.addAll(currentWeekCallAlertBeanList);

            }
        }
        if (secondNextWeekCallAlertBeanList.size() > 0) {
            Collections.sort(secondNextWeekCallAlertBeanList);

            assert currentWeekCallAlertBeanList != null;
            if (currentWeekCallAlertBeanList.size() > 0) {
                Collections.sort(currentWeekCallAlertBeanList);
                for (CallAlertRouterBean alertBean : currentWeekCallAlertBeanList) {
                    callAlertBean.setAssignmentGroup(alertBean.getAssignmentGroup());
                    callAlertBean.setWeekStartDate(secondNextWeekStartDate);
                    callAlertBean.setWeekEndDate(secondNextWeekEndDate);
                    callAlertBean.setPriority(alertBean.getPriority());
                    index = Collections.binarySearch(secondNextWeekCallAlertBeanList, callAlertBean);
                    if (index < 0) {
                        secondNextWeekAlertList.add(alertBean);
                    }
                }
            }
        } else {
            if (null != currentWeekCallAlertBeanList) {
                secondNextWeekAlertList.addAll(currentWeekCallAlertBeanList);

            }
        }
        if (nextWeekAlertList.size() > 0) {
            callAlertDAOImpl.insertCallAlertConfigDetails(nextWeekAlertList,nextWeekStartDate,nextWeekEndDate);
        }
        if (secondNextWeekAlertList.size() > 0) {
            callAlertDAOImpl.insertCallAlertConfigDetails(secondNextWeekAlertList,secondNextWeekStartDate,secondNextWeekEndDate);
        }
    }

    public void updateSlaAlertConfig() throws ParseException {
        List<SLAAlertRouterBean> nextWeekAlertList = new ArrayList<>();
        List<SLAAlertRouterBean> secondNextWeekAlertList = new ArrayList<>();

        String currentWeekStartDate = getCurrentWeekStartDate();
        String currentWeekEndDate = getCurrentWeekEndDate();
        String nextWeekStartDate = getNextWeekStartDate();
        String nextWeekEndDate = getNextWeekEndDate();
        String secondNextWeekStartDate = getSecondNextWeekStartDate();
        String secondNextWeekEndDate = getSecondNextWeekEndDate();

        int index = 0;
        List<SLAAlertRouterBean> currentWeekSlaAlertBeanList=new ArrayList<>();
        List<SLAAlertRouterBean> nextWeekSlaAlertBeanList=new ArrayList<>();
        List<SLAAlertRouterBean> secondNextWeekSlaAlertBeanList=new ArrayList<>();


        Map<Object, Object> slaAlertMap = slaAlertDAOImpl.getSlaAlertConfigForWeekRoaster(currentWeekStartDate, currentWeekEndDate,nextWeekStartDate, nextWeekEndDate,secondNextWeekStartDate, secondNextWeekEndDate);

        if(slaAlertMap.containsKey("currentWeek")){
            currentWeekSlaAlertBeanList= (List<SLAAlertRouterBean>) slaAlertMap.get("currentWeek");
        }
        if(slaAlertMap.containsKey("nextWeek")){
            nextWeekSlaAlertBeanList= (List<SLAAlertRouterBean>) slaAlertMap.get("nextWeek");
        }
        if(slaAlertMap.containsKey("secondNextWeek")){
            secondNextWeekSlaAlertBeanList= (List<SLAAlertRouterBean>) slaAlertMap.get("secondNextWeek");
        }

        SLAAlertRouterBean slaAlertBean = new SLAAlertRouterBean();
        if (nextWeekSlaAlertBeanList.size() > 0) {
            Collections.sort(nextWeekSlaAlertBeanList);

            if (currentWeekSlaAlertBeanList.size() > 0) {
                Collections.sort(currentWeekSlaAlertBeanList);
                for (SLAAlertRouterBean alertBean : currentWeekSlaAlertBeanList) {
                    slaAlertBean.setAssignmentGroup(alertBean.getAssignmentGroup());
                    slaAlertBean.setWeekStartDate(nextWeekStartDate);
                    slaAlertBean.setWeekEndDate(nextWeekEndDate);
                    slaAlertBean.setPriority(alertBean.getPriority());
                    index = Collections.binarySearch(nextWeekSlaAlertBeanList, slaAlertBean);
                    if (index < 0) {
                        nextWeekAlertList.add(alertBean);
                    }
                }
            }
        } else {
            if (null != currentWeekSlaAlertBeanList) {
                for (SLAAlertRouterBean alertBean : currentWeekSlaAlertBeanList) {
                    nextWeekAlertList.add(alertBean);
                }

            }
        }
        if (secondNextWeekSlaAlertBeanList.size() > 0) {
            Collections.sort(secondNextWeekSlaAlertBeanList);

            if (currentWeekSlaAlertBeanList.size() > 0) {
                Collections.sort(currentWeekSlaAlertBeanList);
                for (SLAAlertRouterBean alertBean : currentWeekSlaAlertBeanList) {
                    slaAlertBean.setAssignmentGroup(alertBean.getAssignmentGroup());
                    slaAlertBean.setWeekStartDate(secondNextWeekStartDate);
                    slaAlertBean.setWeekEndDate(secondNextWeekEndDate);
                    slaAlertBean.setPriority(alertBean.getPriority());
                    index = Collections.binarySearch(secondNextWeekSlaAlertBeanList, slaAlertBean);
                    if (index < 0) {
                        secondNextWeekAlertList.add(alertBean);
                    }
                }
            }
        } else {
            if (null != currentWeekSlaAlertBeanList) {
                for (SLAAlertRouterBean currentWeekAlertBean : currentWeekSlaAlertBeanList) {
                    secondNextWeekAlertList.add(currentWeekAlertBean);
                }

            }
        }
        if (nextWeekAlertList.size() > 0) {
            slaAlertDAOImpl.insertSlaAlertConfigDetails(nextWeekAlertList,nextWeekStartDate,nextWeekEndDate);
        }
        if (secondNextWeekAlertList.size() > 0) {
            slaAlertDAOImpl.insertSlaAlertConfigDetails(secondNextWeekAlertList,secondNextWeekStartDate,secondNextWeekEndDate);
        }
    }

    public void updateSlaResponseAlertConfig() throws ParseException {
        List<SLAResponseAlertRouterBean> nextWeekAlertList = new ArrayList<>();
        List<SLAResponseAlertRouterBean> secondNextWeekAlertList = new ArrayList<>();

        String currentWeekStartDate = getCurrentWeekStartDate();
        String currentWeekEndDate = getCurrentWeekEndDate();
        String nextWeekStartDate = getNextWeekStartDate();
        String nextWeekEndDate = getNextWeekEndDate();
        String secondNextWeekStartDate = getSecondNextWeekStartDate();
        String secondNextWeekEndDate = getSecondNextWeekEndDate();

        int index = 0;
        List<SLAResponseAlertRouterBean> currentWeekSlaResponseAlertBeanList=new ArrayList<>();
        List<SLAResponseAlertRouterBean> nextWeekSlaResponseAlertBeanList=new ArrayList<>();
        List<SLAResponseAlertRouterBean> secondNextWeekSlaResponseAlertBeanList=new ArrayList<>();


        Map<Object, Object> slaAlertMap = slaAlertDAOImpl.getSlaResponseAlertConfigForWeekRoaster(currentWeekStartDate, currentWeekEndDate,nextWeekStartDate, nextWeekEndDate,secondNextWeekStartDate, secondNextWeekEndDate);

        if(slaAlertMap.containsKey("currentWeek")){
            currentWeekSlaResponseAlertBeanList= (List<SLAResponseAlertRouterBean>) slaAlertMap.get("currentWeek");
        }
        if(slaAlertMap.containsKey("nextWeek")){
            nextWeekSlaResponseAlertBeanList= (List<SLAResponseAlertRouterBean>) slaAlertMap.get("nextWeek");
        }
        if(slaAlertMap.containsKey("secondNextWeek")){
            secondNextWeekSlaResponseAlertBeanList= (List<SLAResponseAlertRouterBean>) slaAlertMap.get("secondNextWeek");
        }

        SLAResponseAlertRouterBean slaAlertBean = new SLAResponseAlertRouterBean();
        if (nextWeekSlaResponseAlertBeanList.size() > 0) {
            Collections.sort(nextWeekSlaResponseAlertBeanList);

            if (currentWeekSlaResponseAlertBeanList.size() > 0) {
                Collections.sort(currentWeekSlaResponseAlertBeanList);
                for (SLAResponseAlertRouterBean alertBean : currentWeekSlaResponseAlertBeanList) {
                    slaAlertBean.setAssignmentGroup(alertBean.getAssignmentGroup());
                    slaAlertBean.setWeekStartDate(nextWeekStartDate);
                    slaAlertBean.setWeekEndDate(nextWeekEndDate);
                    slaAlertBean.setPriority(alertBean.getPriority());
                    index = Collections.binarySearch(nextWeekSlaResponseAlertBeanList, slaAlertBean);
                    if (index < 0) {
                        nextWeekAlertList.add(alertBean);
                    }
                }
            }
        } else {
            if (null != currentWeekSlaResponseAlertBeanList) {
                for (SLAResponseAlertRouterBean alertBean : currentWeekSlaResponseAlertBeanList) {
                    nextWeekAlertList.add(alertBean);
                }

            }
        }
        if (secondNextWeekSlaResponseAlertBeanList.size() > 0) {
            Collections.sort(secondNextWeekSlaResponseAlertBeanList);

            if (currentWeekSlaResponseAlertBeanList.size() > 0) {
                Collections.sort(currentWeekSlaResponseAlertBeanList);
                for (SLAResponseAlertRouterBean alertBean : currentWeekSlaResponseAlertBeanList) {
                    slaAlertBean.setAssignmentGroup(alertBean.getAssignmentGroup());
                    slaAlertBean.setWeekStartDate(secondNextWeekStartDate);
                    slaAlertBean.setWeekEndDate(secondNextWeekEndDate);
                    slaAlertBean.setPriority(alertBean.getPriority());
                    index = Collections.binarySearch(secondNextWeekSlaResponseAlertBeanList, slaAlertBean);
                    if (index < 0) {
                        secondNextWeekAlertList.add(alertBean);
                    }
                }
            }
        } else {
            if (null != currentWeekSlaResponseAlertBeanList) {
                for (SLAResponseAlertRouterBean currentWeekAlertBean : currentWeekSlaResponseAlertBeanList) {
                    secondNextWeekAlertList.add(currentWeekAlertBean);
                }

            }
        }
        if (nextWeekAlertList.size() > 0) {
            slaAlertDAOImpl.insertSlaResponseAlertConfigDetails(nextWeekAlertList,nextWeekStartDate,nextWeekEndDate);
        }
        if (secondNextWeekAlertList.size() > 0) {
            slaAlertDAOImpl.insertSlaResponseAlertConfigDetails(secondNextWeekAlertList,secondNextWeekStartDate,secondNextWeekEndDate);
        }

    }

    public void updateAutoAssignmentMapping() throws ParseException {
        List<AssignmentMappingRouterBean> nextWeekAlertList = new ArrayList<>();
        List<AssignmentMappingRouterBean> secondNextWeekAlertList = new ArrayList<>();

        String currentWeekStartDate = getCurrentWeekStartDate();
        String currentWeekEndDate = getCurrentWeekEndDate();
        String nextWeekStartDate = getNextWeekStartDate();
        String nextWeekEndDate = getNextWeekEndDate();
        String secondNextWeekStartDate = getSecondNextWeekStartDate();
        String secondNextWeekEndDate = getSecondNextWeekEndDate();

        int index;
        List<AssignmentMappingRouterBean> currentWeekAssignmentMappingBeanList=new ArrayList<>();
        List<AssignmentMappingRouterBean> nextWeekAssignmentMappingBeanList=new ArrayList<>();
        List<AssignmentMappingRouterBean> secondNextWeekAssignmentMappingBeanList=new ArrayList<>();


        Map<Object, Object> assignmentMap = autoAssignmentDAOImpl.getAssignmentMappingForWeekRoaster(currentWeekStartDate, currentWeekEndDate,nextWeekStartDate, nextWeekEndDate,secondNextWeekStartDate, secondNextWeekEndDate);

        if(assignmentMap.containsKey("currentWeek")){
            currentWeekAssignmentMappingBeanList= (List<AssignmentMappingRouterBean>) assignmentMap.get("currentWeek");
        }
        if(assignmentMap.containsKey("nextWeek")){
            nextWeekAssignmentMappingBeanList= (List<AssignmentMappingRouterBean>) assignmentMap.get("nextWeek");
        }
        if(assignmentMap.containsKey("secondNextWeek")){
            secondNextWeekAssignmentMappingBeanList= (List<AssignmentMappingRouterBean>) assignmentMap.get("secondNextWeek");
        }

        if (nextWeekAssignmentMappingBeanList.size() > 0) {
            Collections.sort(nextWeekAssignmentMappingBeanList);

            if (currentWeekAssignmentMappingBeanList.size() > 0) {

                Collections.sort(currentWeekAssignmentMappingBeanList);

                for (AssignmentMappingRouterBean alertBean : currentWeekAssignmentMappingBeanList) {

                    AssignmentMappingRouterBean assignmentMappingRouterBean = AssignmentMappingRouterBean.builder()
                            .assignmentGroup(alertBean.getAssignmentGroup())
                            .weekStartDate(nextWeekStartDate)
                            .weekEndDate(nextWeekEndDate)
                            .build();

                    index = Collections.binarySearch(nextWeekAssignmentMappingBeanList, assignmentMappingRouterBean);
                    if (index < 0) {
                        nextWeekAlertList.add(alertBean);
                    }
                }
            }
        } else {
            if (null != currentWeekAssignmentMappingBeanList) {
                nextWeekAlertList.addAll(currentWeekAssignmentMappingBeanList);

            }
        }
        if (secondNextWeekAssignmentMappingBeanList.size() > 0) {

            Collections.sort(secondNextWeekAssignmentMappingBeanList);
            assert currentWeekAssignmentMappingBeanList != null;

            if (currentWeekAssignmentMappingBeanList.size() > 0) {

                Collections.sort(currentWeekAssignmentMappingBeanList);

                for (AssignmentMappingRouterBean alertBean : currentWeekAssignmentMappingBeanList) {
                    AssignmentMappingRouterBean assignmentMappingRouterBean = AssignmentMappingRouterBean.builder()
                            .assignmentGroup(alertBean.getAssignmentGroup())
                            .weekStartDate(secondNextWeekStartDate)
                            .weekEndDate(secondNextWeekEndDate)
                            .build();
                    index = Collections.binarySearch(secondNextWeekAssignmentMappingBeanList, assignmentMappingRouterBean);
                    if (index < 0) {
                        secondNextWeekAlertList.add(alertBean);
                    }
                }
            }
        } else {
            if (null != currentWeekAssignmentMappingBeanList) {
                secondNextWeekAlertList.addAll(currentWeekAssignmentMappingBeanList);

            }
        }
        if (nextWeekAlertList.size() > 0) {
            autoAssignmentDAOImpl.insertAssignmentMappingDetails(nextWeekAlertList,nextWeekStartDate,nextWeekEndDate);
        }
        if (secondNextWeekAlertList.size() > 0) {
            autoAssignmentDAOImpl.insertAssignmentMappingDetails(secondNextWeekAlertList,secondNextWeekStartDate,secondNextWeekEndDate);
        }
    }

    public void updateShiftRoasterData() throws ParseException {
        List<ShiftRoasterBean> nextWeekRoasterList = new ArrayList<>();
        List<ShiftRoasterBean> secondNextWeekRoasterList = new ArrayList<>();

        String currentWeekStartDate = getCurrentWeekStartDate();
        String currentWeekEndDate = getCurrentWeekEndDate();
        String nextWeekStartDate = getNextWeekStartDate();
        String nextWeekEndDate = getNextWeekEndDate();
        String secondNextWeekStartDate = getSecondNextWeekStartDate();
        String secondNextWeekEndDate = getSecondNextWeekEndDate();

        int index;
        List<ShiftRoasterBean> currentWeekRoasterMappingBeanList=new ArrayList<>();
        List<ShiftRoasterBean> nextWeekRoasterMappingBeanList=new ArrayList<>();
        List<ShiftRoasterBean> secondNextWeekRoasterMappingBeanList=new ArrayList<>();


        Map<Object, Object> assignmentMap = autoAssignmentDAOImpl.getShiftRoaster(currentWeekStartDate, currentWeekEndDate,nextWeekStartDate, nextWeekEndDate,secondNextWeekStartDate, secondNextWeekEndDate);

        if(assignmentMap.containsKey("currentWeek")){
            currentWeekRoasterMappingBeanList= (List<ShiftRoasterBean>) assignmentMap.get("currentWeek");
        }
        if(assignmentMap.containsKey("nextWeek")){
            nextWeekRoasterMappingBeanList= (List<ShiftRoasterBean>) assignmentMap.get("nextWeek");
        }
        if(assignmentMap.containsKey("secondNextWeek")){
            secondNextWeekRoasterMappingBeanList= (List<ShiftRoasterBean>) assignmentMap.get("secondNextWeek");
        }

        if (nextWeekRoasterMappingBeanList.size() > 0) {
            Collections.sort(nextWeekRoasterMappingBeanList);

            if (currentWeekRoasterMappingBeanList.size() > 0) {

                Collections.sort(currentWeekRoasterMappingBeanList);

                for (ShiftRoasterBean roasterBean : currentWeekRoasterMappingBeanList) {

                    ShiftRoasterBean shiftRoasterBean = ShiftRoasterBean.builder()
                            .assignmentGroup(roasterBean.getAssignmentGroup())
                            .weekStartDate(nextWeekStartDate)
                            .weekEndDate(nextWeekEndDate)
                            .build();

                    index = Collections.binarySearch(nextWeekRoasterMappingBeanList, shiftRoasterBean);
                    if (index < 0) {
                        nextWeekRoasterList.add(roasterBean);
                    }
                }
            }
        } else {
            if (null != currentWeekRoasterMappingBeanList) {
                nextWeekRoasterList.addAll(currentWeekRoasterMappingBeanList);

            }
        }
        if (secondNextWeekRoasterMappingBeanList.size() > 0) {

            Collections.sort(secondNextWeekRoasterMappingBeanList);
            assert currentWeekRoasterMappingBeanList != null;

            if (currentWeekRoasterMappingBeanList.size() > 0) {

                Collections.sort(currentWeekRoasterMappingBeanList);

                for (ShiftRoasterBean roasterBean : currentWeekRoasterMappingBeanList) {
                    ShiftRoasterBean shiftRoasterBean = ShiftRoasterBean.builder()
                            .assignmentGroup(roasterBean.getAssignmentGroup())
                            .weekStartDate(secondNextWeekStartDate)
                            .weekEndDate(secondNextWeekEndDate)
                            .build();
                    index = Collections.binarySearch(secondNextWeekRoasterMappingBeanList, shiftRoasterBean);
                    if (index < 0) {
                        secondNextWeekRoasterList.add(roasterBean);
                    }
                }
            }
        } else {
            if (null != currentWeekRoasterMappingBeanList) {
                secondNextWeekRoasterList.addAll(currentWeekRoasterMappingBeanList);

            }
        }
        if (nextWeekRoasterList.size() > 0) {
            autoAssignmentDAOImpl.insertShiftRoasterDetails(nextWeekRoasterList,nextWeekStartDate,nextWeekEndDate);
        }
        if (secondNextWeekRoasterList.size() > 0) {
            autoAssignmentDAOImpl.insertShiftRoasterDetails(secondNextWeekRoasterList,secondNextWeekStartDate,secondNextWeekEndDate);
        }
    }

    private String getSecondNextWeekEndDate() throws ParseException {
        Calendar calendar = Calendar.getInstance();
        while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
            calendar.add(Calendar.DATE, 1);
        }
        calendar.add(Calendar.DATE, 14);
        return formatDate(calendar);
    }

    private String getSecondNextWeekStartDate() throws ParseException {
        Calendar calendar = Calendar.getInstance();
        while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            calendar.add(Calendar.DATE, -1);
        }
        calendar.add(Calendar.DATE, 14);
        return formatDate(calendar);
    }

    private String getCurrentWeekStartDate() throws ParseException {
        Calendar calendar = Calendar.getInstance();
        while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            calendar.add(Calendar.DATE, -1);
        }
        return formatDate(calendar);
    }

    private String getCurrentWeekEndDate() throws ParseException {
        Calendar calendar = Calendar.getInstance();
        while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
            calendar.add(Calendar.DATE, 1);
        }
        //calendar.add(Calendar.DATE, 1);
        return formatDate(calendar);
    }

    private String formatDate(Calendar calendar) throws ParseException {
        String dateStr = calendar.getTime().toString();
        DateFormat formatter = new SimpleDateFormat("E MMM dd HH:mm:ss Z yyyy");
        Date date = formatter.parse(dateStr);

        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        //String formatedDate = cal.get(Calendar.DATE) + "/" + (cal.get(Calendar.MONTH) + 1) + "/" + cal.get(Calendar.YEAR);
        LocalDate ldObj = LocalDate.of(cal.get(Calendar.YEAR), (cal.get(Calendar.MONTH) + 1) , cal.get(Calendar.DATE));
        String formatedDate =ldObj.toString();
        return formatedDate;
    }

    private String getNextWeekStartDate() throws ParseException {
        Calendar calendar = Calendar.getInstance();
        while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            calendar.add(Calendar.DATE, -1);
        }
        calendar.add(Calendar.DATE, 7);
        return formatDate(calendar);


    }

    private String getNextWeekEndDate() throws ParseException {
        Calendar calendar = Calendar.getInstance();
        while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
            calendar.add(Calendar.DATE, 1);
        }
        calendar.add(Calendar.DATE, 7);
        return formatDate(calendar);
    }

}

