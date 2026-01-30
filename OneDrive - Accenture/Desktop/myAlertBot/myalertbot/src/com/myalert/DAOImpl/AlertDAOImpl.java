package com.myalert.DAOImpl;

import java.io.Serializable;

public class AlertDAOImpl implements Serializable{

	private static final long serialVersionUID = 1474793369719269351L;

	/*public static String SaveCallDtls(CallBean callBean){
		Connection connect = null;
		try{
			Map<String, String> map =Configurations.GetConfig();
			String url = map.get("DBurl");
			String username = map.get("DBusername");
			String password = map.get("DBpassword");
			Class.forName(map.get("ClassforName"));
			connect = DriverManager.getConnection(url, username, password);
			Statement  stmt = connect.createStatement();
			if(callBean.getIncPriority()!=null && callBean.getSource()!=null){
			String Deleteqry = "Delete from CALL_CONFIG where ASSGN_GRP_DTL='"+callBean.getAssignGrpCall()+"' AND SUPPORT_WINDOW_CALL='"+callBean.getSupportWindowCall()+"' AND SOURCE_DTL ='"+callBean.getSource()+"' AND CRITERIA_DTL='" +callBean.getIncPriority()+"'";
			stmt.executeUpdate(Deleteqry);
			}
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
			String enabled;
			if(callBean.isEnabledCall()){
			 enabled="true";
			}else{
			 enabled="false";
			}
			if(callBean.getIncPriority()!=null){
					String qry ="INSERT INTO CALL_CONFIG VALUES('"+callBean.getSource()+"','"
															  	+callBean.getIncPriority()+"','"
															  	+callBean.getAssignGrpCall()+"','"
															  	+callBean.getCallUrl()+"','"
															  	+callBean.getAccountSid()+"','"
															  	+callBean.getAuthToken()+"','"
															  	+callBean.getFromNumber()+"','"
															  	+callBean.getToNumber()+"','"
													  			+callBean.getDefaultNo()+"','"
											  					+callBean.getUpdatedTime()+"','"
									  							+callBean.getUpdatedUserId()+"','"
									  							+sdf.format(callBean.getStartTime())+"','"
					  											+sdf.format(callBean.getEndTime())+"','"
					  											+callBean.getNoAttemptCall()+"','"
					  											+callBean.getSupportWindowCall()+"','"
															  	+enabled+"')";
					stmt.executeUpdate(qry);
				}
		}catch(Exception e){
			e.printStackTrace();
		}finally {
			try {
				connect.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return null;
	}

	public static CallBean GetCallData(CallBean callBean){
		Connection connect = null;
		try{
			Map<String, String> map =Configurations.GetConfig();
			String url = map.get("DBurl");
			String username = map.get("DBusername");
			String password = map.get("DBpassword");

			Class.forName(map.get("ClassforName"));
			connect = DriverManager.getConnection(url, username, password);
			String qrys ="select * from CALL_CONFIG where ASSGN_GRP_DTL='"+callBean.getAssignGrpCall()+"' AND SUPPORT_WINDOW_CALL='"+callBean.getSupportWindowCall()+"' AND SOURCE_DTL='"+callBean.getSource() +"' AND CRITERIA_DTL='"+callBean.getIncPriority()+"'";
			PreparedStatement pstmts = connect.prepareStatement(qrys);
			ResultSet rss = pstmts.executeQuery();
			boolean have =rss.next();
			if(have){
				CallBean localBeans  = new CallBean();
				localBeans.setSource(rss.getString(1));
				localBeans.setIncPriority(rss.getString(2));
				localBeans.setAssignGrpCall(rss.getString(3));
				localBeans.setCallUrl(rss.getString(4));
				localBeans.setAccountSid(rss.getString(5));
				localBeans.setAuthToken(rss.getString(6));
				localBeans.setFromNumber(rss.getString(7));
				localBeans.setToNumber(rss.getString(8));
				localBeans.setDefaultNo(rss.getString(9));
				localBeans.setUpdatedTime(rss.getString(10));
				localBeans.setUpdatedUserId(rss.getString(11));
				SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
				localBeans.setStartTime(sdf.parse(rss.getString(12)));
				localBeans.setEndTime(sdf.parse(rss.getString(13)));
				localBeans.setNoAttemptCall(rss.getString(14));
				localBeans.setSupportWindowCall(rss.getString(15));
				if("true".equals(rss.getString(16))){
					localBeans.setEnabledCall(true);
				}else{
					localBeans.setEnabledCall(false);
				}
				return localBeans;
			}

		}catch(Exception e){
			e.printStackTrace();
		}finally {
			try {
				connect.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return null;
	}


	public static String SaveSMSDtls(SMSBean smsBean){
		Connection connect = null;
		try{
			Map<String, String> map =Configurations.GetConfig();
			String url = map.get("DBurl");
			String username = map.get("DBusername");
			String password = map.get("DBpassword");
			Class.forName(map.get("ClassforName"));
			connect = DriverManager.getConnection(url, username, password);
			Statement  stmt = connect.createStatement();
			if(smsBean.getIncPriority()!=null && smsBean.getSource()!=null){
			String Deleteqry = "Delete from SMS_CONFIG where ASSGN_GRP_DTL='"+smsBean.getAssignGrpSMS()+"' AND SUPPORT_WINDOW_SMS='"+smsBean.getSupportWindowSMS()+"' AND SOURCE_DTL='"+smsBean.getSource() +"' AND CRITERIA_DTL='"+smsBean.getIncPriority()+"'";
			stmt.executeUpdate(Deleteqry);
			}
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
			String enabled;
			if(smsBean.isEnabledSMS()){
			 enabled="true";
			}else{
			 enabled="false";
			}
			if(smsBean.getIncPriority()!=null){
					String qry ="INSERT INTO SMS_CONFIG VALUES('"+smsBean.getSource()+"','"
															  	+smsBean.getIncPriority()+"','"
															  	+smsBean.getAssignGrpSMS()+"','"
															  	+smsBean.getSmsUrl()+"','"
															  	+smsBean.getAccountSMSSid()+"','"
															  	+smsBean.getAuthSMSToken()+"','"
															  	+smsBean.getToSMSNumber()+"','"
															  	+smsBean.getFromSMSNumber()+"','"
													  			+smsBean.getDefaultSMSNo()+"','"
											  					+smsBean.getUpdatedTime()+"','"
									  							+smsBean.getUpdatedUserId()+"','"
									  							+sdf.format(smsBean.getStartTimeSMS())+"','"
					  											+sdf.format(smsBean.getEndTimeSMS())+"','"
					  											+smsBean.getSupportWindowSMS()+"','"
															  	+enabled+"')";
					stmt.executeUpdate(qry);
				}
		}catch(Exception e){
			e.printStackTrace();
		}finally {
			try {
				connect.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return null;
	}

	public static SMSBean GetSMSData(SMSBean smsBean){
		Connection connect = null;
		try{
			Map<String, String> map =Configurations.GetConfig();
			String url = map.get("DBurl");
			String username = map.get("DBusername");
			String password = map.get("DBpassword");

			Class.forName(map.get("ClassforName"));
			connect = DriverManager.getConnection(url, username, password);
			String qrys ="select * from SMS_CONFIG where ASSGN_GRP_DTL='"+smsBean.getAssignGrpSMS()+"' AND SUPPORT_WINDOW_SMS='"+smsBean.getSupportWindowSMS()+"' AND SOURCE_DTL='"+smsBean.getSource() +"' AND CRITERIA_DTL='"+smsBean.getIncPriority()+"'";
			PreparedStatement pstmts = connect.prepareStatement(qrys);
			ResultSet rss = pstmts.executeQuery();
			boolean have =rss.next();
			if(have){
				SMSBean localBeans  = new SMSBean();
				localBeans.setSource(rss.getString(1));
				localBeans.setIncPriority(rss.getString(2));
				localBeans.setAssignGrpSMS(rss.getString(3));
				localBeans.setSmsUrl(rss.getString(4));
				localBeans.setAccountSMSSid(rss.getString(5));
				localBeans.setAuthSMSToken(rss.getString(6));
				localBeans.setToSMSNumber(rss.getString(7));
				localBeans.setFromSMSNumber(rss.getString(8));
				localBeans.setDefaultSMSNo(rss.getString(9));
				localBeans.setUpdatedTime(rss.getString(10));
				localBeans.setUpdatedUserId(rss.getString(11));
				SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
				localBeans.setStartTimeSMS(sdf.parse(rss.getString(12)));
				localBeans.setEndTimeSMS(sdf.parse(rss.getString(13)));
				localBeans.setSupportWindowSMS(rss.getString(14));
				if("true".equals(rss.getString(15))){
					localBeans.setEnabledSMS(true);
				}else{
					localBeans.setEnabledSMS(false);
				}
				return localBeans;
			}

		}catch(Exception e){
			e.printStackTrace();
		}finally {
			try {
				connect.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return null;
	}*/
}
