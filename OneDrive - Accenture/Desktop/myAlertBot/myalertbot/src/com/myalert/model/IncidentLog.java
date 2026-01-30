package com.myalert.model;

import java.io.Serializable;
import java.util.Date;

import javax.faces.bean.SessionScoped;


@SessionScoped
public class IncidentLog implements Serializable{


	/**
	 *
	 */
	private static final long serialVersionUID = 2038679928774852299L;

	public IncidentLog() {
		super();
	}

	private String incidentNo;
	private String incPriority;
	private String assignGrp;
	private String incidentStatus;
	private Date created_at;
	private Date updated_at;
	private String source;


	public String getIncidentNo() {
		return incidentNo;
	}
	public void setIncidentNo(String incidentNo) {
		this.incidentNo = incidentNo;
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
	public String getIncidentStatus() {
		return incidentStatus;
	}
	public void setIncidentStatus(String incidentStatus) {
		this.incidentStatus = incidentStatus;
	}
	public Date getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Date created_at) {
		this.created_at = created_at;
	}
	public String getSource() {
		return source;
	}
	public void setSource(String source) {
		this.source = source;
	}
	public Date getUpdated_at() {
		return updated_at;
	}
	public void setUpdated_at(Date updated_at) {
		this.updated_at = updated_at;
	}



}
