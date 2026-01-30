package com.myalert.model;

import java.io.Serializable;
import java.util.Date;

import javax.faces.bean.SessionScoped;


@SessionScoped
public class UserComments implements Serializable{



	/**
	 *
	 */
	private static final long serialVersionUID = -4552358377094120492L;

	public UserComments() {
		super();
	}

	private String incidentNo;
	private Date logged_at;
	private String comments;
	private String assign_group;
	private String priority;

	public String getAssign_group() {
		return assign_group;
	}
	public void setAssign_group(String assign_group) {
		this.assign_group = assign_group;
	}
	public String getPriority() {
		return priority;
	}
	public void setPriority(String priority) {
		this.priority = priority;
	}
	public String getIncidentNo() {
		return incidentNo;
	}
	public void setIncidentNo(String incidentNo) {
		this.incidentNo = incidentNo;
	}
	public Date getLogged_at() {
		return logged_at;
	}
	public void setLogged_at(Date logged_at) {
		this.logged_at = logged_at;
	}
	public String getComments() {
		return comments;
	}
	public void setComments(String comments) {
		this.comments = comments;
	}




}
