package com.myalert.model;

import java.io.Serializable;
import java.util.Date;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

@ManagedBean
@SessionScoped
public class SlackBean implements Serializable {


	private static final long serialVersionUID = -3795172115888531213L;

	private String source;
	private String incPriority;
	private String assignGrp;
	private String SlackUri;
	private String username;
	private String password;
	private String channel;
	private String host;
	private String updatedTime;
	private String updatedUserId;
	private Date startTime;
	private Date endTime;
	private String supportWindowSlack;
	private boolean enabledSlack =false;
	private String text;
	public String getSource() {
		return source;
	}
	public void setSource(String source) {
		this.source = source;
	}
	public String getIncPriority() {
		return incPriority;
	}
	public void setIncPriority(String incPriority) {
		this.incPriority = incPriority;
	}
	public String getAssignGrp() {
		return assignGrp;
	}
	public void setAssignGrp(String assignGrp) {
		this.assignGrp = assignGrp;
	}
	public String getSlackUri() {
		return SlackUri;
	}
	public void setSlackUri(String slackUri) {
		SlackUri = slackUri;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getChannel() {
		return channel;
	}
	public void setChannel(String channel) {
		this.channel = channel;
	}
	public String getHost() {
		return host;
	}
	public void setHost(String host) {
		this.host = host;
	}
	public String getUpdatedTime() {
		return updatedTime;
	}
	public void setUpdatedTime(String updatedTime) {
		this.updatedTime = updatedTime;
	}
	public String getUpdatedUserId() {
		return updatedUserId;
	}
	public void setUpdatedUserId(String updatedUserId) {
		this.updatedUserId = updatedUserId;
	}
	public Date getStartTime() {
		return startTime;
	}
	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}
	public Date getEndTime() {
		return endTime;
	}
	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}
	public boolean isEnabledSlack() {
		return enabledSlack;
	}
	public void setEnabledSlack(boolean enabledSlack) {
		this.enabledSlack = enabledSlack;
	}
	public String getText() {
		return text;
	}
	public void setText(String text) {
		this.text = text;
	}
	public String getSupportWindowSlack() {
		return supportWindowSlack;
	}
	public void setSupportWindowSlack(String supportWindowSlack) {
		this.supportWindowSlack = supportWindowSlack;
	}
}
