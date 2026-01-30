package com.myalert.model;

public class CommunicationAPIConfig {

	private String callUrl;
	private String callAccountSID;
	private String authToken;
	private String callFromNumber;

	public String getCallUrl() {
		return callUrl;
	}
	public void setCallUrl(String callUrl) {
		this.callUrl = callUrl;
	}
	public String getCallAccountSID() {
		return callAccountSID;
	}
	public void setCallAccountSID(String callAccountSID) {
		this.callAccountSID = callAccountSID;
	}
	public String getAuthToken() {
		return authToken;
	}
	public void setAuthToken(String authToken) {
		this.authToken = authToken;
	}
	public String getCallFromNumber() {
		return callFromNumber;
	}
	public void setCallFromNumber(String callFromNumber) {
		this.callFromNumber = callFromNumber;
	}
}
