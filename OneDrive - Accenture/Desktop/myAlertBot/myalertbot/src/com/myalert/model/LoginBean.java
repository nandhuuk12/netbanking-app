package com.myalert.model;

import java.io.Serializable;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

@ManagedBean
@SessionScoped
public class LoginBean implements Serializable{

	private static final long serialVersionUID = 7898105422795125026L;

	private String userId;
	private String userName;
	private String password;
	private String encryptpassword;
	private String loggedInTime;
	private String mobileNumber;
	private String email;
	private String otp;
	private boolean showOTP=false;
	private String newPassword;
	private String confirmNewPassword;
	private boolean showNewPassword =false;
	private boolean loggedIn =false;

	public LoginBean() {
	}


	public LoginBean(String userId, String userName, String password, String encryptpassword, String loggedInTime,
			String mobileNumber, String email, String otp, boolean showOTP, String newPassword,
			String confirmNewPassword, boolean showNewPassword) {
		super();
		this.userId = userId;
		this.userName = userName;
		this.password = password;
		this.encryptpassword = encryptpassword;
		this.loggedInTime = loggedInTime;
		this.mobileNumber = mobileNumber;
		this.email = email;
		this.otp = otp;
		this.showOTP = showOTP;
		this.newPassword = newPassword;
		this.confirmNewPassword = confirmNewPassword;
		this.showNewPassword = showNewPassword;
	}


	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getLoggedInTime() {
		return loggedInTime;
	}
	public void setLoggedInTime(String loggedInTime) {
		this.loggedInTime = loggedInTime;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public boolean isShowOTP() {
		return showOTP;
	}

	public void setShowOTP(boolean showOTP) {
		this.showOTP = showOTP;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getConfirmNewPassword() {
		return confirmNewPassword;
	}

	public void setConfirmNewPassword(String confirmNewPassword) {
		this.confirmNewPassword = confirmNewPassword;
	}

	public boolean isShowNewPassword() {
		return showNewPassword;
	}

	public void setShowNewPassword(boolean showNewPassword) {
		this.showNewPassword = showNewPassword;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getEncryptpassword() {
		return encryptpassword;
	}

	public void setEncryptpassword(String encryptpassword) {
		this.encryptpassword = encryptpassword;
	}


	public boolean isLoggedIn() {
		return loggedIn;
	}


	public void setLoggedIn(boolean loggedIn) {
		this.loggedIn = loggedIn;
	}

}
