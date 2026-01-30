package com.myalert.DAOImpl;

import java.io.Serializable;
import java.sql.ResultSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.model.LoginBean;
import com.myalert.utils.DBUtil;

public class LoginDAOImpl implements Serializable{

	private static final long serialVersionUID = 5935486487069216910L;
	private final static Logger logger = LoggerFactory.getLogger(LoginDAOImpl.class);


	public static LoginBean GetUserDtls(String userId){

		LoginBean bean = null;
		ResultSet rss = null;
		DBUtil dbUtil = null;
		try{

			String qrys ="select * from user_dtl_login where user_id='"+userId+"'";
			bean = new LoginBean();

			dbUtil = new DBUtil();
			rss = dbUtil.executePreparedStatment(qrys);
			boolean have =rss.next();
			if(have){
				bean.setUserName(rss.getString(1));
				bean.setEncryptpassword(rss.getString(2));
				bean.setLoggedInTime(rss.getString(3));
				bean.setEmail(rss.getString(4));
				bean.setMobileNumber(rss.getString(5));
			}
		}catch(Exception e){
			logger.error("Exception in GetUserDtls method of LoginBean : "+ e);
		}finally{

			dbUtil.closeConnection(rss);
		}

		return bean;
	}


	public static LoginBean UpdateLoggedInTime(String userId, String time){
		LoginBean bean = null;
		DBUtil dbUtil = null;
		try{
			String qrys ="update user_dtl_login set logged_in_time='"+time+"' where user_id='"+userId+"'";
			bean = new LoginBean();

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(qrys);
		}catch(Exception e){
			logger.error("Exception in UpdateLoggedInTime method of LoginBean : "+ e);
		}finally{
			dbUtil.closeConnection(null);
		}
		return bean;
	}


	public static LoginBean UpdateNewPassword(String userId, String pwd){
		LoginBean bean = null;
		DBUtil dbUtil = null;

		try{
			String qrys ="update user_dtl_login set password='"+pwd+"' where user_id='"+userId+"'";
			bean = new LoginBean();

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(qrys);
		}catch(Exception e){
			logger.error("Exception in UpdateNewPassword method of LoginBean : "+ e);
		}finally{
			dbUtil.closeConnection(null);
		}
		return bean;
	}



}
