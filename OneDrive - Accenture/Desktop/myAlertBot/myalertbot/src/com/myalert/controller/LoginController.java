package com.myalert.controller;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import org.primefaces.context.RequestContext;

import com.myalert.DAOImpl.LoginDAOImpl;
import com.myalert.model.LoginBean;
import com.myalert.session.SessionBean;
import com.myalert.utils.Encryption;
import com.myalert.utils.Utility;

@ManagedBean
@ViewScoped
public class LoginController implements Serializable {

	private static final long serialVersionUID = -8919434099915137584L;

	@ManagedProperty(value = "#{loginBean}")
	private LoginBean bean;
	@ManagedProperty(value = "#{sessionBean}")
	private SessionBean session;
	private String otp;


	public String DoLogin() {
		try {

			if ("".equals(getBean().getUserName()) ||getBean().getUserName().equals(null)) {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Enter Username"));
			} else if ("".equals(getBean().getPassword())||getBean().getPassword().equals(null)) {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Enter Password"));
			} else {
				LoginBean lbean = LoginDAOImpl.GetUserDtls(getBean().getUserName());
				String encryptPwd = Encryption.encryptPassword(getBean().getPassword());
				Date d = new Date();
				SimpleDateFormat sdf = new SimpleDateFormat("dd.MMM.yyy HH:mm:ss a z");
				if (encryptPwd.equals(lbean.getEncryptpassword())) {
					LoginDAOImpl.UpdateLoggedInTime(getBean().getUserName(), sdf.format(d));
					lbean.setLoggedIn(true);
					getSession().setLoginBean(lbean);
					LoginBean bean = new LoginBean();
					setBean(lbean);
					return "alertconfig";
				}else{
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Username/password is incorrect."));
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public String sendOTP() {
		try {
			if ("".equals(getBean().getUserId())) {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Enter UserName"));
			}
			if ("".equals(getBean().getEmail()) && "".equals(getBean().getMobileNumber())) {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Enter Email/Mobile Number"));
			} else {
				LoginBean lbean = LoginDAOImpl.GetUserDtls(getBean().getUserId());

				if (!"".equals(getBean().getEmail()) && getBean().getEmail().equals(lbean.getEmail())) {
					char[] otp = Utility.getOTP(5);
					Map<String, String> maps = new HashMap<>();
					maps.put("to_number", lbean.getMobileNumber());
					maps.put("text", "OTP to reset password:" + String.valueOf(otp));
					setOtp(String.valueOf(otp));
					Utility.SendSMS(maps);
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "OTP send to registered number"));
					getBean().setShowOTP(true);
				} else if (!"".equals(getBean().getMobileNumber())
						&& getBean().getMobileNumber().equals(lbean.getMobileNumber())) {
					char[] otp = Utility.getOTP(5);
					Map<String, String> maps = new HashMap<>();
					maps.put("to_number", lbean.getMobileNumber());
					maps.put("text", "OTP to reset password:" + String.valueOf(otp));
					setOtp(String.valueOf(otp));
					Utility.SendSMS(maps);
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "OTP send to registered number"));
					getBean().setShowOTP(true);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public void checkOTP() {
		try {
			if ("".equals(getBean().getOtp())) {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Enter OTP sent to registered number"));
			} else {
				if (getOtp().equals(getBean().getOtp())) {
					getBean().setShowNewPassword(true);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String ResetPassword() {
		try {
			if ("".equals(getBean().getNewPassword())) {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Enter new password"));
			} else if ("".equals(getBean().getConfirmNewPassword())) {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Enter new confirm password"));
			} else {
				if (getBean().getNewPassword().equals(getBean().getConfirmNewPassword())) {
					LoginDAOImpl.UpdateNewPassword(getBean().getUserId(), Encryption.encryptPassword(getBean().getNewPassword()));
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_INFO, "INFO", "New password updated successfully."));
					RequestContext context = RequestContext.getCurrentInstance();
					context.execute("PF('resetpwd').hide();");
				}else{
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "New password and confirm password does not match."));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public String Logout(){
		try{
			LoginBean bean = getSession().getLoginBean();
			bean.setLoggedIn(false);
			getSession().setLoginBean(bean);
			return "/login.xhtml?faces-redirect=true";
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}

	public LoginBean getBean() {
		return bean;
	}

	public void setBean(LoginBean bean) {
		this.bean = bean;
	}

	public SessionBean getSession() {
		return session;
	}

	public void setSession(SessionBean session) {
		this.session = session;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

}
