package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.util.HashMap;

import org.apache.log4j.Logger;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

import com.myalert.utils.DBUtil;


@ComponentScan
@Component
public class AssignmentGroupDAOImpl {

    private final static Logger logger = Logger.getLogger(AssignmentGroupDAOImpl.class);

    public HashMap<String, String> getAccentureTeamsChannelWebhookLink(String assignmentGroup){

        DBUtil dbUtil = null;
        ResultSet rss = null;

        String query;

        try{

            query = "select teams_channel,app_grp from assignment_group_mapping where Queue_name = '"+assignmentGroup+"'";

            dbUtil = new DBUtil();

            rss  = dbUtil.executePreparedStatment(query);

            if (rss.next()){
            	String teams_channel = rss.getString("teams_channel");
            	String app_grp = rss.getString("app_grp");
            	HashMap<String, String> map = new HashMap<>();
            	map.put("teams_channel", teams_channel);
            	map.put("app_grp", app_grp);
                return map;
            }

        }catch(Exception e){
            logger.error("Exception in getting teams channel link method of AssignGroupDAOImpl : "+ e);
        }finally{

            assert dbUtil != null;
            dbUtil.closeConnection(rss);
        }

        return null;
    }
}
