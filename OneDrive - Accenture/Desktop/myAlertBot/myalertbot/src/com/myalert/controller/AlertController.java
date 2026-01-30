package com.myalert.controller;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import com.myalert.model.CallBean;
import com.myalert.model.LoginBean;
import com.myalert.model.SMSBean;
import com.myalert.session.SessionBean;
import com.myalert.utils.Configurations;

@ManagedBean
@ViewScoped
public class AlertController implements Serializable {

	private static final long serialVersionUID = 4894754767553834955L;

	@ManagedProperty(value = "#{callBean}")
	private CallBean callBean;

	@ManagedProperty(value = "#{smsBean}")
	private SMSBean smsBean;

	@ManagedProperty(value = "#{sessionBean}")
	private SessionBean sessionbean;

	@ManagedProperty(value = "#{loginBean}")
	private LoginBean loginBean;

	private String source;
	private String IncPriority;
	private String supportWindow;
	private String assignGrp;
	private boolean callSetting = false;
	private boolean smsSetting = false;
	private boolean enableSeverity = false;
	private boolean enableRegion = false;
	private boolean enableAssignGrp = false;
	private boolean enableCall = true;
	private boolean enableSMS = true;
	private Map<String, String> sourceMap;
	private Map<String, String> severityMap;
	private Map<String, String> assignMap;
	private Map<String, String> regionMap;

	@PostConstruct
	public void init() {
		try {
			GetSourceData();
			GetSeverityData();
			GetAssignGrpData();
			GetRegionData();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void checkService() {
		try {
			setEnableSeverity(true);
			setEnableRegion(true);
			setEnableAssignGrp(true);

			if (getSource() != null && getIncPriority() != null && getSupportWindow() != null
					&& getAssignGrp() != null) {
				CallBean bean = new CallBean();
				bean.setSource(getSource());
				bean.setIncPriority(getIncPriority());
				bean.setAssignGrpCall(getAssignGrp());
				bean.setSupportWindowCall(getSupportWindow());

				SMSBean beansms = new SMSBean();
				beansms.setSource(getSource());
				beansms.setIncPriority(getIncPriority());
				beansms.setAssignGrpSMS(getAssignGrp());
				beansms.setSupportWindowSMS(getSupportWindow());

				GetCallData(bean);
				GetSMSData(beansms);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String ChangeStatus(String Channel) {

		if ("call".equals(Channel)) {
			if (getSource() != null && getIncPriority() != null && getSupportWindow() != null
					&& getAssignGrp() != null) {
				CallBean bean = new CallBean();
				bean.setSource(getSource());
				bean.setIncPriority(getIncPriority());
				bean.setAssignGrpCall(getAssignGrp());
				bean.setSupportWindowCall(getSupportWindow());
				GetCallData(bean);
				setCallSetting(true);
				setSmsSetting(false);
			}

		} else if ("sms".equals(Channel)) {
			if (getSource() != null && getIncPriority() != null && getSupportWindow() != null
					&& getAssignGrp() != null) {
				SMSBean beansms = new SMSBean();
				beansms.setSource(getSource());
				beansms.setIncPriority(getIncPriority());
				beansms.setAssignGrpSMS(getAssignGrp());
				beansms.setSupportWindowSMS(getSupportWindow());
				GetSMSData(beansms);
				setSmsSetting(true);
				setCallSetting(false);
			}

		}
		return null;
	}

	public String SaveCallDtls() {
		try {
			Date d = new Date();

			getCallBean().setSource(getSource());
			getCallBean().setIncPriority(getIncPriority());
			getCallBean().setAssignGrpCall(getAssignGrp());
			getCallBean().setSupportWindowCall(getSupportWindow());
			SimpleDateFormat sdfs = new SimpleDateFormat("dd.MMM.yyy HH:mm:ss a z");
			getCallBean().setUpdatedTime(sdfs.format(d));
			getCallBean().setUpdatedUserId(getLoginBean().getUserName());
			SaveCallDtls(getCallBean());
			CallBean callbean = new CallBean();
			setCallBean(callbean);
			SMSBean smsbean = new SMSBean();
			setSmsBean(smsbean);
			setSource(null);
			setIncPriority(null);
			setSupportWindow(null);
			setAssignGrp(null);
			setCallSetting(false);
			setEnableCall(true);
			setEnableSMS(true);
			setEnableSeverity(false);
			setEnableRegion(false);
			setEnableAssignGrp(false);
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "Call configuration is saved."));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public String SaveSMSDtls() {
		try {
			Date d = new Date();
			getSmsBean().setSource(getSource());
			getSmsBean().setIncPriority(getIncPriority());
			getSmsBean().setAssignGrpSMS(getAssignGrp());
			getSmsBean().setSupportWindowSMS(getSupportWindow());
			SimpleDateFormat sdfs = new SimpleDateFormat("dd.MMM.yyy HH:mm:ss a z");
			getSmsBean().setUpdatedTime(sdfs.format(d));
			getSmsBean().setUpdatedUserId(getLoginBean().getUserName());
			SaveSMSDtls(getSmsBean());
			CallBean callbean = new CallBean();
			setCallBean(callbean);
			SMSBean smsbean = new SMSBean();
			setSmsBean(smsbean);
			setSource(null);
			setIncPriority(null);
			setSupportWindow(null);
			setAssignGrp(null);
			setSmsSetting(false);
			setEnableCall(true);
			setEnableSMS(true);
			setEnableSeverity(false);
			setEnableRegion(false);
			setEnableAssignGrp(false);
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "SMS configuration is saved."));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public String SaveCallDtls(CallBean callBean) {
		Connection connect = null;
		try {
			Map<String, String> map = Configurations.GetConfig();
			String url = map.get("DBurl");
			String username = map.get("DBusername");
			String password = map.get("DBpassword");
			Class.forName(map.get("ClassforName"));
			connect = DriverManager.getConnection(url, username, password);
			Statement stmt = connect.createStatement();
			if (callBean.getIncPriority() != null && callBean.getSource() != null) {
				String Deleteqry = "delete from call_config where assgn_grp_dtl='" + callBean.getAssignGrpCall()
						+ "' and support_window_call='" + callBean.getSupportWindowCall() + "' and source_dtl ='"
						+ callBean.getSource() + "' and criteria_dtl='" + callBean.getIncPriority() + "'";
				stmt.executeUpdate(Deleteqry);
			}
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
			String enabled;
			if (callBean.isEnabledCall()) {
				enabled = "true";
			} else {
				enabled = "false";
			}
			if (callBean.getIncPriority() != null) {
				String qry = "insert into call_config values('" + callBean.getSource() + "','"
						+ callBean.getIncPriority() + "','" + callBean.getAssignGrpCall() + "','"
						+ callBean.getCallUrl() + "','" + callBean.getAccountSid() + "','" + callBean.getAuthToken()
						+ "','" + callBean.getFromNumber() + "','" + callBean.getPrimaryNumber() + "','"
						+ callBean.getSecondaryNumber() + "','" + callBean.getEscalationNumber() + "','"
						+ callBean.getUpdatedTime() + "','" + callBean.getUpdatedUserId() + "','"
						+ sdf.format(callBean.getStartTime()) + "','" + sdf.format(callBean.getEndTime()) + "','"
						+ callBean.getSupportWindowCall() + "','" + enabled + "')";
				stmt.executeUpdate(qry);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				connect.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return null;
	}

	public String SaveSMSDtls(SMSBean smsBean) {
		Connection connect = null;
		try {
			Map<String, String> map = Configurations.GetConfig();
			String url = map.get("DBurl");
			String username = map.get("DBusername");
			String password = map.get("DBpassword");
			Class.forName(map.get("ClassforName"));
			connect = DriverManager.getConnection(url, username, password);
			Statement stmt = connect.createStatement();
			if (smsBean.getIncPriority() != null && smsBean.getSource() != null) {
				String Deleteqry = "delete from sms_config where assgn_grp_dtl='" + smsBean.getAssignGrpSMS()
						+ "' and support_window_sms='" + smsBean.getSupportWindowSMS() + "' and source_dtl='"
						+ smsBean.getSource() + "' and criteria_dtl='" + smsBean.getIncPriority() + "'";
				stmt.executeUpdate(Deleteqry);
			}
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
			String enabled;
			if (smsBean.isEnabledSMS()) {
				enabled = "true";
			} else {
				enabled = "false";
			}
			if (smsBean.getIncPriority() != null) {
				String qry = "insert into sms_config values('" + smsBean.getSource() + "','" + smsBean.getIncPriority()
						+ "','" + smsBean.getAssignGrpSMS() + "','" + smsBean.getAccountSMSSid() + "','"
						+ smsBean.getAuthSMSToken() + "','" + smsBean.getFromSMSNumber() + "','"
						+ smsBean.getPrimarySMSNumber() + "','" + smsBean.getSecondarySMSNumber() + "','"
						+ smsBean.getEscalationSMSNumber() + "','" + smsBean.getUpdatedTime() + "','"
						+ smsBean.getUpdatedUserId() + "','" + sdf.format(smsBean.getStartTimeSMS()) + "','"
						+ sdf.format(smsBean.getEndTimeSMS()) + "','" + smsBean.getSupportWindowSMS() + "','" + enabled
						+ "')";
				stmt.executeUpdate(qry);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				connect.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return null;
	}

	public void GetCallData(CallBean callBean) {
		Connection connect = null;
		try {
			Map<String, String> map = Configurations.GetConfig();
			String url = map.get("DBurl");
			String username = map.get("DBusername");
			String password = map.get("DBpassword");
			CallBean localBean = new CallBean();
			setCallBean(localBean);

			Class.forName(map.get("ClassforName"));
			connect = DriverManager.getConnection(url, username, password);
			String qrys = "select * from call_config where assgn_grp_dtl='" + callBean.getAssignGrpCall()
					+ "' and support_window_call='" + callBean.getSupportWindowCall() + "' and source_dtl='"
					+ callBean.getSource() + "' and criteria_dtl='" + callBean.getIncPriority() + "'";
			PreparedStatement pstmts = connect.prepareStatement(qrys);
			ResultSet rss = pstmts.executeQuery();
			boolean have = rss.next();
			if (have) {
				CallBean localBeans = new CallBean();
				localBeans.setSource(rss.getString(1));
				localBeans.setIncPriority(rss.getString(2));
				localBeans.setAssignGrpCall(rss.getString(3));
				localBeans.setCallUrl(rss.getString(4));
				localBeans.setAccountSid(rss.getString(5));
				localBeans.setAuthToken(rss.getString(6));
				localBeans.setFromNumber(rss.getString(7));
				localBeans.setPrimaryNumber(rss.getString(8));
				localBeans.setSecondaryNumber(rss.getString(9));
				localBeans.setEscalationNumber(rss.getString(10));
				localBeans.setUpdatedTime(rss.getString(11));
				localBeans.setUpdatedUserId(rss.getString(12));
				SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
				localBeans.setStartTime(sdf.parse(rss.getString(13)));
				localBeans.setEndTime(sdf.parse(rss.getString(14)));
				localBeans.setSupportWindowCall(rss.getString(15));
				if ("true".equals(rss.getString(16))) {
					localBeans.setEnabledCall(true);
				} else {
					localBeans.setEnabledCall(false);
				}
				setCallBean(localBeans);
				setEnableCall(false);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				connect.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public void GetSMSData(SMSBean smsBean) {
		Connection connect = null;
		try {
			Map<String, String> map = Configurations.GetConfig();
			String url = map.get("DBurl");
			String username = map.get("DBusername");
			String password = map.get("DBpassword");

			SMSBean localBean = new SMSBean();
			setSmsBean(localBean);

			Class.forName(map.get("ClassforName"));
			connect = DriverManager.getConnection(url, username, password);
			String qrys = "select * from sms_config where assgn_grp_dtl='" + smsBean.getAssignGrpSMS()
					+ "' and support_window_sms='" + smsBean.getSupportWindowSMS() + "' and source_dtl='"
					+ smsBean.getSource() + "' and criteria_dtl='" + smsBean.getIncPriority() + "'";
			PreparedStatement pstmts = connect.prepareStatement(qrys);
			ResultSet rss = pstmts.executeQuery();
			boolean have = rss.next();
			if (have) {
				SMSBean localBeans = new SMSBean();
				localBeans.setSource(rss.getString(1));
				localBeans.setIncPriority(rss.getString(2));
				localBeans.setAssignGrpSMS(rss.getString(3));
				localBeans.setAccountSMSSid(rss.getString(4));
				localBeans.setAuthSMSToken(rss.getString(5));
				localBeans.setFromSMSNumber(rss.getString(6));
				localBeans.setPrimarySMSNumber(rss.getString(7));
				localBeans.setSecondarySMSNumber(rss.getString(8));
				localBeans.setEscalationSMSNumber(rss.getString(9));
				localBeans.setUpdatedTime(rss.getString(10));
				localBeans.setUpdatedUserId(rss.getString(11));
				SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
				localBeans.setStartTimeSMS(sdf.parse(rss.getString(12)));
				localBeans.setEndTimeSMS(sdf.parse(rss.getString(13)));
				localBeans.setSupportWindowSMS(rss.getString(14));
				if ("true".equals(rss.getString(15))) {
					localBeans.setEnabledSMS(true);
				} else {
					localBeans.setEnabledSMS(false);
				}
				setSmsBean(localBeans);
				setEnableSMS(false);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				connect.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public void updateStatus(String channel) {
		Connection connect = null;
		try {
			if (getSource() != null && getIncPriority() != null && getSupportWindow() != null
					&& getAssignGrp() != null) {
				if ("call".equals(channel)) {
					Map<String, String> map = Configurations.GetConfig();
					String url = map.get("DBurl");
					String username = map.get("DBusername");
					String password = map.get("DBpassword");

					Class.forName(map.get("ClassforName"));
					connect = DriverManager.getConnection(url, username, password);
					String qry = null;
					if (getCallBean().isEnabledCall()) {
						qry = "update call_config set enabled ='true'";
					} else {
						qry = "update call_config set enabled ='false'";
					}

					String qry2 = " where assgn_grp_dtl='" + callBean.getAssignGrpCall() + "' and support_window_call='"
							+ getCallBean().getSupportWindowCall() + "' and source_dtl='" + getCallBean().getSource()
							+ "' and criteria_dtl='" + getCallBean().getIncPriority() + "'";
					Statement stmt = connect.createStatement();
					stmt.executeUpdate(qry + qry2);
					if (getCallBean().isEnabledCall()) {
						FacesContext.getCurrentInstance().addMessage(null,
								new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "Call configuration turned ON."));
					} else {
						FacesContext.getCurrentInstance().addMessage(null,
								new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "Call configuration turned OFF."));
					}

				} else if ("sms".equals(channel)) {

					Map<String, String> map = Configurations.GetConfig();
					String url = map.get("DBurl");
					String username = map.get("DBusername");
					String password = map.get("DBpassword");

					Class.forName(map.get("ClassforName"));
					connect = DriverManager.getConnection(url, username, password);
					String qry = null;
					if (getSmsBean().isEnabledSMS()) {
						qry = "update sms_config set enabled ='true'";
					} else {
						qry = "update sms_config set enabled ='false'";
					}

					String qry2 = " where assgn_grp_dtl='" + getSmsBean().getAssignGrpSMS()
							+ "' and support_window_sms='" + getSmsBean().getSupportWindowSMS() + "' and source_dtl='"
							+ getSmsBean().getSource() + "' and criteria_dtl='" + getSmsBean().getIncPriority() + "'";
					Statement stmt = connect.createStatement();
					stmt.executeUpdate(qry + qry2);
					if (getSmsBean().isEnabledSMS()) {
						FacesContext.getCurrentInstance().addMessage(null,
								new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "SMS configuration turned ON."));
					} else {
						FacesContext.getCurrentInstance().addMessage(null,
								new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "SMS configuration turned OFF."));
					}

				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				connect.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public String GetSourceData() {
		try {
			Connection connect = null;
			try {
				Map<String, String> map = Configurations.GetConfig();
				String url = map.get("DBurl");
				String username = map.get("DBusername");
				String password = map.get("DBpassword");
				Map<String, String> smap = new LinkedHashMap<>();
				Class.forName(map.get("ClassforName"));
				connect = DriverManager.getConnection(url, username, password);
				String qrys = "select lookup_name,lookup_value from lookup_dtls where lookup_id='source' and enabled='y'";
				PreparedStatement pstmts = connect.prepareStatement(qrys);
				ResultSet rss = pstmts.executeQuery();
				while (rss.next()) {
					smap.put(rss.getString(1), rss.getString(2));
				}
				setSourceMap(smap);

			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				try {
					connect.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public String GetSeverityData() {
		try {
			Connection connect = null;
			try {
				Map<String, String> map = Configurations.GetConfig();
				String url = map.get("DBurl");
				String username = map.get("DBusername");
				String password = map.get("DBpassword");
				Map<String, String> smap = new LinkedHashMap<>();
				Class.forName(map.get("ClassforName"));
				connect = DriverManager.getConnection(url, username, password);
				String qrys = "select lookup_name,lookup_value from lookup_dtls where lookup_id='severity' and enabled='y'";
				PreparedStatement pstmts = connect.prepareStatement(qrys);
				ResultSet rss = pstmts.executeQuery();
				while (rss.next()) {
					smap.put(rss.getString(1), rss.getString(2));
				}
				setSeverityMap(smap);

			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				try {
					connect.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public String GetAssignGrpData() {
		try {
			Connection connect = null;
			try {
				Map<String, String> map = Configurations.GetConfig();
				String url = map.get("DBurl");
				String username = map.get("DBusername");
				String password = map.get("DBpassword");
				Map<String, String> smap = new LinkedHashMap<>();
				Class.forName(map.get("ClassforName"));
				connect = DriverManager.getConnection(url, username, password);
				String qrys = "select lookup_name,lookup_value from lookup_dtls where lookup_id='assgngrp' and enabled='y'";
				PreparedStatement pstmts = connect.prepareStatement(qrys);
				ResultSet rss = pstmts.executeQuery();
				while (rss.next()) {
					smap.put(rss.getString(1), rss.getString(2));
				}
				setAssignMap(smap);

			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				try {
					connect.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public String GetRegionData() {
		try {
			Connection connect = null;
			try {
				Map<String, String> map = Configurations.GetConfig();
				String url = map.get("DBurl");
				String username = map.get("DBusername");
				String password = map.get("DBpassword");
				Map<String, String> smap = new LinkedHashMap<>();
				Class.forName(map.get("ClassforName"));
				connect = DriverManager.getConnection(url, username, password);
				String qrys = "select lookup_name,lookup_value from lookup_dtls where lookup_id='supportregion' and enabled='y'";
				PreparedStatement pstmts = connect.prepareStatement(qrys);
				ResultSet rss = pstmts.executeQuery();
				while (rss.next()) {
					smap.put(rss.getString(1), rss.getString(2));
				}
				setRegionMap(smap);

			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				try {
					connect.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getIncPriority() {
		return IncPriority;
	}

	public void setIncPriority(String incPriority) {
		IncPriority = incPriority;
	}

	public LoginBean getLoginBean() {
		return loginBean;
	}

	public void setLoginBean(LoginBean loginBean) {
		this.loginBean = loginBean;
	}

	public CallBean getCallBean() {
		return callBean;
	}

	public void setCallBean(CallBean callBean) {
		this.callBean = callBean;
	}

	public SMSBean getSmsBean() {
		return smsBean;
	}

	public void setSmsBean(SMSBean smsBean) {
		this.smsBean = smsBean;
	}

	public String getSupportWindow() {
		return supportWindow;
	}

	public void setSupportWindow(String supportWindow) {
		this.supportWindow = supportWindow;
	}

	public String getAssignGrp() {
		return assignGrp;
	}

	public void setAssignGrp(String assignGrp) {
		this.assignGrp = assignGrp;
	}

	public boolean isCallSetting() {
		return callSetting;
	}

	public void setCallSetting(boolean callSetting) {
		this.callSetting = callSetting;
	}

	public boolean isSmsSetting() {
		return smsSetting;
	}

	public void setSmsSetting(boolean smsSetting) {
		this.smsSetting = smsSetting;
	}

	public SessionBean getSessionbean() {
		return sessionbean;
	}

	public void setSessionbean(SessionBean sessionbean) {
		this.sessionbean = sessionbean;
	}

	public Map<String, String> getSourceMap() {
		return sourceMap;
	}

	public void setSourceMap(Map<String, String> sourceMap) {
		this.sourceMap = sourceMap;
	}

	public Map<String, String> getSeverityMap() {
		return severityMap;
	}

	public void setSeverityMap(Map<String, String> severityMap) {
		this.severityMap = severityMap;
	}

	public Map<String, String> getAssignMap() {
		return assignMap;
	}

	public void setAssignMap(Map<String, String> assignMap) {
		this.assignMap = assignMap;
	}

	public Map<String, String> getRegionMap() {
		return regionMap;
	}

	public void setRegionMap(Map<String, String> regionMap) {
		this.regionMap = regionMap;
	}

	public boolean isEnableSeverity() {
		return enableSeverity;
	}

	public void setEnableSeverity(boolean enableSeverity) {
		this.enableSeverity = enableSeverity;
	}

	public boolean isEnableRegion() {
		return enableRegion;
	}

	public void setEnableRegion(boolean enableRegion) {
		this.enableRegion = enableRegion;
	}

	public boolean isEnableCall() {
		return enableCall;
	}

	public void setEnableCall(boolean enableCall) {
		this.enableCall = enableCall;
	}

	public boolean isEnableSMS() {
		return enableSMS;
	}

	public void setEnableSMS(boolean enableSMS) {
		this.enableSMS = enableSMS;
	}

	public boolean isEnableAssignGrp() {
		return enableAssignGrp;
	}

	public void setEnableAssignGrp(boolean enableAssignGrp) {
		this.enableAssignGrp = enableAssignGrp;
	}

}
