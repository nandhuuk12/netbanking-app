package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import com.myalert.model.ResourceVO;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MyAlertDBConstants;

public class ResourceDAOImpl extends MyAlertDBConstants{

	private final static Logger logger = Logger.getLogger(ResourceDAOImpl.class);

	public List<ResourceVO> getResourceDetails(){

		DBUtil dbUtil = null;
		ResultSet rss = null;
		List<ResourceVO> resourceList = null;

		ResourceVO resourceVO = null;

		final String resourceQuery = "select resource_id, resource_name, assignment_group, application, phone_number from resource_dtls;";

		try{

			dbUtil = new DBUtil();
			resourceList = new ArrayList<>();

			rss = dbUtil.executePreparedStatment(resourceQuery);

			while(rss.next()){

				resourceVO = new ResourceVO();
				resourceVO.setResourceID(rss.getString("resource_id"));
				resourceVO.setResourceName(rss.getString("resource_name"));
				resourceVO.setAssignmentGroup(rss.getString("assignment_group"));
				resourceVO.setApplication(rss.getString("application"));
				resourceVO.setPhoneNumber(rss.getString("phone_number"));

				resourceList.add(resourceVO);
			}
		}catch(Exception e){

			logger.error("Exception in getResourceDetails method of ResourceDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rss);
		}

		return resourceList;
	}
}
