package com.myalert.model;

import lombok.Data;

@Data
public class Incident implements Comparable<Incident>{
	String number;
	String caller_id = "";
	String priority = "";
	String impact = "";
	String urgency = "";
	String short_description;
	String description;
	String opened_by = "";
	String opened_at;
	String updated_on;
	String contact_type = "";
	String incident_state = "";
	String u_categorization;
	String company;
	String severity = "";
	String location;
	String assignedGroup;
	String correlation_id = "";
	String assigned_to;
	String logged_at;
	String comment_count;
	String comment_updated_on;
	String comment_author;
	char comments_flag;
	String isCommentUpdate;
    private String ageing;
	private String remainingTime;
	private int ageingMinutes;
	private int remainingMinutes;
	private String RAGStatus;
	private String applicationGroup;
	private String alertId;
	private int levelValue;
	private String numberLevel;
	private String sysId;
	private String breachedDays;
	private String oldPriority;
	private String oldIncidentState;
	private String oldAssignmentGroup;
	private String application;
	private String previousUpdatedAt;
	private String updatedBy;
	private String ruleName;
	private String ruleTriggered;
	private String respondedAt;
	private String commProcessed;
	private String majorIncidentState;
	private String resolvedAt;
	private String closedAt;
	private String teamsWebhookLink;
	private boolean isBASDAssignmentGroup;
	private String teamsMsg;


    public String getComment_count() {
		return comment_count;
	}

	public void setComment_count(String comment_count) {
		this.comment_count = comment_count;
	}

	public String getComment_updated_on() {
		return comment_updated_on;
	}

	public void setComment_updated_on(String comment_updated_on) {
		this.comment_updated_on = comment_updated_on;
	}

	public String getComment_author() {
		return comment_author;
	}

	public void setComment_author(String comment_author) {
		this.comment_author = comment_author;
	}

	public char getComments_flag() {
		return comments_flag;
	}

	public void setComments_flag(char comments_flag) {
		this.comments_flag = comments_flag;
	}

	public String getPreviousUpdatedAt() {
		return previousUpdatedAt;
	}

	public void setPreviousUpdatedAt(String previousUpdatedAt) {
		this.previousUpdatedAt = previousUpdatedAt;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public String getRuleName() {
		return ruleName;
	}

	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}

	public String getRuleTriggered() {
		return ruleTriggered;
	}

	public void setRuleTriggered(String ruleTriggered) {
		this.ruleTriggered = ruleTriggered;
	}

	public String getRespondedAt() {
		return respondedAt;
	}

	public void setRespondedAt(String respondedAt) {
		this.respondedAt = respondedAt;
	}

	public String getCommProcessed() {
		return commProcessed;
	}

	public void setCommProcessed(String commProcessed) {
		this.commProcessed = commProcessed;
	}

	public String getMajorIncidentState() {
		return majorIncidentState;
	}

	public void setMajorIncidentState(String majorIncidentState) {
		this.majorIncidentState = majorIncidentState;
	}

	public String getResolvedAt() {
		return resolvedAt;
	}

	public void setResolvedAt(String resolvedAt) {
		this.resolvedAt = resolvedAt;
	}

	public String getClosedAt() {
		return closedAt;
	}

	public void setClosedAt(String closedAt) {
		this.closedAt = closedAt;
	}

	public String getTeamsWebhookLink() {
		return teamsWebhookLink;
	}

	public void setTeamsWebhookLink(String teamsWebhookLink) {
		this.teamsWebhookLink = teamsWebhookLink;
	}

	public boolean isBASDAssignmentGroup() {
		return isBASDAssignmentGroup;
	}

	public void setBASDAssignmentGroup(boolean isBASDAssignmentGroup) {
		this.isBASDAssignmentGroup = isBASDAssignmentGroup;
	}

	public String getTeamsMsg() {
        return teamsMsg;
    }

    public void setTeamsMsg(String teamsMsg) {
        this.teamsMsg = teamsMsg;
    }


	public String getApplication() {
		return application;
	}

	public void setApplication(String application) {
		this.application = application;
	}

	public int getLevelValue() {
		return levelValue;
	}

	public void setLevelValue(int levelValue) {
		this.levelValue = levelValue;
	}

	public String getOldPriority() {
		return oldPriority;
	}

	public void setOldPriority(String oldPriority) {
		this.oldPriority = oldPriority;
	}

	public String getOldIncidentState() {
		return oldIncidentState;
	}

	public void setOldIncidentState(String oldIncidentState) {
		this.oldIncidentState = oldIncidentState;
	}

	public String getOldAssignmentGroup() {
		return oldAssignmentGroup;
	}

	public void setOldAssignmentGroup(String oldAssignmentGroup) {
		this.oldAssignmentGroup = oldAssignmentGroup;
	}

	public String getBreachedDays() {
		return breachedDays;
	}

	public void setBreachedDays(String breachedDays) {
		this.breachedDays = breachedDays;
	}

	public String getSysId() {
		return sysId;
	}

	public void setSysId(String sysId) {
		this.sysId = sysId;
	}

	public String getApplicationGroup() {
		return applicationGroup;
	}

	public void setApplicationGroup(String applicationGroup) {
		this.applicationGroup = applicationGroup;
	}

	public int getAgeingMinutes() {
		return ageingMinutes;
	}

	public void setAgeingMinutes(int ageingMinutes) {
		this.ageingMinutes = ageingMinutes;
	}

	public int getRemainingMinutes() {
		return remainingMinutes;
	}

	public void setRemainingMinutes(int remainingMinutes) {
		this.remainingMinutes = remainingMinutes;
	}
    public String getRAGStatus() {
		return RAGStatus;
	}

	public void setRAGStatus(String rAGStatus) {
		RAGStatus = rAGStatus;
	}

	public String getAgeing() {
		return ageing;
	}

	public void setAgeing(String ageing) {
		this.ageing = ageing;
	}

	public String getRemainingTime() {
		return remainingTime;
	}

	public void setRemainingTime(String remainingTime) {
		this.remainingTime = remainingTime;
	}

	public String getLogged_at() {
		return logged_at;
	}

	public void setLogged_at(String logged_at) {
		this.logged_at = logged_at;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getNumber() {
		return number;
	}
	public void setNumber(String number) {
		this.number = number;
	}
	public String getCaller_id() {
		return caller_id;
	}
	public void setCaller_id(String caller_id) {
		this.caller_id = caller_id;
	}
	public String getPriority() {
		return priority;
	}
	public void setPriority(String priority) {
		this.priority = priority;
	}
	public String getShort_description() {
		return short_description;
	}
	public void setShort_description(String short_description) {
		this.short_description = short_description;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getOpened_by() {
		return opened_by;
	}
	public void setOpened_by(String opened_by) {
		this.opened_by = opened_by;
	}
	public String getImpact() {
		return impact;
	}
	public void setImpact(String impact) {
		this.impact = impact;
	}
	public String getUrgency() {
		return urgency;
	}
	public void setUrgency(String urgency) {
		this.urgency = urgency;
	}
	public String getOpened_at() {
		return opened_at;
	}
	public void setOpened_at(String opened_at) {
		this.opened_at = opened_at;
	}
	public String getContact_type() {
		return contact_type;
	}
	public void setContact_type(String contact_type) {
		this.contact_type = contact_type;
	}
	public String getIncident_state() {
		return incident_state;
	}
	public void setIncident_state(String incident_state) {
		this.incident_state = incident_state;
	}
	public String getUpdated_on() {
		return updated_on;
	}
	public void setUpdated_on(String updated_on) {
		this.updated_on = updated_on;
	}
	public String getCorrelation_id() {
		return correlation_id;
	}
	public void setCorrelation_id(String correlation_id) {
		this.correlation_id = correlation_id;
	}
	public String getAssignedGroup() {
		return assignedGroup;
	}
	public void setAssignedGroup(String assignedGroup) {
		this.assignedGroup = assignedGroup;
	}
	public String getU_categorization() {
		return u_categorization;
	}
	public void setU_categorization(String u_categorization) {
		this.u_categorization = u_categorization;
	}
	public String getCompany() {
		return company;
	}
	public void setCompany(String company) {
		this.company = company;
	}
	public String getSeverity() {
		return severity;
	}
	public void setSeverity(String severity) {
		this.severity = severity;
	}
	public String getAssigned_to() {
		return assigned_to;
	}
	public void setAssigned_to(String assigned_to) {
		this.assigned_to = assigned_to;
	}
	public String getCommentCount() {
		return comment_count;
	}
	public void setCommentCount(String comment_count) {
		this.comment_count = comment_count;
	}
	public String getmaxUpdatedDate() {
		return comment_updated_on;
	}
	public void setmaxUpdatedDate(String comment_updated_on) {
		this.comment_updated_on = comment_updated_on;
	}

	public String getCommentAuthor() {
		return comment_author;
	}
	public void setCommentAuthor(String comment_author) {
		this.comment_author = comment_author;
	}

	public char getCommentsFlag() {
		return comments_flag;
	}
	public void setCommentsFlag(char c) {
		this.comments_flag = c;
	}
	public String getAlertId() {
		return alertId;
	}

	public void setAlertId(String alertId) {
		this.alertId = alertId;
	}

	public String getNumberLevel() {
		return numberLevel;
	}

	public void setNumberLevel(String numberLevel) {
		this.numberLevel = numberLevel;
	}

	public String getIsCommentUpdate() {
		return isCommentUpdate;
	}

	public void setIsCommentUpdate(String isCommentUpdate) {
		this.isCommentUpdate = isCommentUpdate;
	}

	@Override
	public int compareTo(Incident incident) {

		int diff = 0;

		if(!number.equalsIgnoreCase(incident.getNumber())){

			diff = number.compareTo(incident.getNumber());
		}

		return diff;
	}

}
