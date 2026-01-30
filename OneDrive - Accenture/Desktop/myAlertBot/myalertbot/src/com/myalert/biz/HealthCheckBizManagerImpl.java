package com.myalert.biz;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.myalert.DAOImpl.HealthCheckDAOImpl;
import com.myalert.model.HealthCheckValues;

@Service
public class HealthCheckBizManagerImpl {

	private final static Logger logger = Logger.getLogger(HealthCheckBizManagerImpl.class);

	@Autowired
	HealthCheckDAOImpl healthCheckDAOImpl;

	public List<HealthCheckValues> getHealthCheckValues(){

		List<HealthCheckValues> valuesList = null;

		try{

			valuesList  = healthCheckDAOImpl.getHealthCheckValues();

		}catch(Exception e){

			logger.error("Exception in getHealthCheckValues mthod of HealthCheckBizManagerImpl : "+ e);
		}

		return valuesList;
	}
}
