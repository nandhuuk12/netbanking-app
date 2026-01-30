package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;

import com.myalert.model.Incident;
import com.myalert.model.User;
import com.myalert.model.UserAcceptance;
import com.myalert.utils.DBUtil;
import com.myalert.utils.Utility;

@Component
public class UserAcceptanceDAOImpl {
    private final static Logger logger = Logger.getLogger(UserAcceptanceDAOImpl.class);

    public int insertUserAcceptanceData(UserAcceptance userAcceptance){

        String currentTime = Utility.getCurrentDatetime("CET");
        DBUtil dbUtil = null;
        int executionCode = 0;
        try {
            dbUtil = new DBUtil();
            String userName = "";
            if (userAcceptance.getUserName()!=null){
                userName = userAcceptance.getUserName();
            }

            String qry = "insert into user_acceptance (incidentNumber,userId,resource_name,assignmentGroup,created) VALUES('"
                    + userAcceptance.getIncidentNumber() + "','"
                    + userAcceptance.getUserId() + "','"
                    + userName + "','"
                    + userAcceptance.getAssignmentGroup() + "','"
                    + currentTime + "')";
            executionCode = dbUtil.executeUpdate(qry);

        } catch (Exception e) {
            logger.error("Exception in insertUserAcceptanceData : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(null);
        }
        return executionCode;
    }

    public User getUserAcceptanceRecordIfExists(Incident incident){

        final StringBuilder builder = new StringBuilder();
        DBUtil dbUtil = null;
        ResultSet rs = null;
        List<User> users = new ArrayList<>();

        try{

            dbUtil = new DBUtil();
            builder.append("select * from user_acceptance where incidentNumber = '")
                    .append(incident.getNumber()).append("'").append(" and assignmentGroup = '")
                    .append(incident.getAssignedGroup()).append("'");
            rs = dbUtil.executePreparedStatment(builder.toString());

            while(rs.next()){
                String userId =  rs.getString("userId");
                String userName =  rs.getString("resource_name");
                String createdDate =  rs.getString("created");
                User user = new User();
                user.setUserId(userId);
                user.setUserName(userName);
                user.setCreatedDate(createdDate);
                users.add(user);
            }

            if (users.size()>0) {
                users.removeIf(user -> {
                    SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    try {
                        Date userDate = format.parse(user.getCreatedDate());
                        Date incidentLoggedDate = format.parse(incident.getLogged_at());
                        return userDate.before(incidentLoggedDate);
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    return false;
                });

                if (users.size()>0){
                    return users.stream().findFirst().get();
                }
            }

        }catch(Exception e){
            logger.error("Exception in isUserAcceptanceRecordExists method of UserAcceptanceDAOImpl : "+ e.getLocalizedMessage(), e);
        }finally{

            assert dbUtil != null;
            dbUtil.closeConnection(rs);
        }

        return null;
    }
}
