package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.myalert.model.FailOverFunction;
import com.myalert.utils.DBUtil;

@Component
public class FailOverDAOImpl {

    private final static Logger logger = LoggerFactory.getLogger(FailOverDAOImpl.class);

    public static List<FailOverFunction> getFailOverConfig(){

        DBUtil dbUtil = null;
        ResultSet rs = null;
        List<FailOverFunction> failOverFunctionList = new ArrayList<>();

        try{

            dbUtil = new DBUtil();

            String query = "select * from fail_over_functions ";

            rs = dbUtil.executePreparedStatment(query);

            while(rs.next()) {
                FailOverFunction failOverFunction = new FailOverFunction();
                failOverFunction.setFunctionName(rs.getString("name"));
                failOverFunction.setEnabled(rs.getString("enabled"));
                failOverFunctionList.add(failOverFunction);
            }

        }catch(Exception e){

            logger.error("Exception in getFailOverConfig method of FailOverDAOImpl : "+ e.getLocalizedMessage(), e);
        }finally{

            assert dbUtil != null;
            dbUtil.closeConnection(rs);
        }

        return failOverFunctionList;
    }

    public static Optional<String> getEnabledStatus(String functionName,List<FailOverFunction> failOverFunctionList){
        if (failOverFunctionList.size()>0) {
            return failOverFunctionList.stream()
                    .filter(failOverFunction -> failOverFunction.getFunctionName().equalsIgnoreCase(functionName))
                    .map(FailOverFunction::getEnabled)
                    .findFirst();
        }

        return Optional.empty();
    }
}
