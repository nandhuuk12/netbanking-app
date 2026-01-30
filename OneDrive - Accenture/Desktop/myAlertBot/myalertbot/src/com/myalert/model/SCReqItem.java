package com.myalert.model;

public class SCReqItem implements Comparable<SCReqItem>{

	String number;
	String short_description;
	String assignment_group;
	String state;
	String priority;
	String assigned_to;
	String work_notes;
	String comments_and_work_notes;
	String created_by;
	String created;
	String updated_by;
	String updated;
	String cat_item;

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getShort_description() {
		return short_description;
	}

	public void setShort_description(String short_description) {
		this.short_description = short_description;
	}

	public String getAssignment_group() {
		return assignment_group;
	}

	public void setAssignment_group(String assignment_group) {
		this.assignment_group = assignment_group;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getPriority() {
		return priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
	}

	public String getAssigned_to() {
		return assigned_to;
	}

	public void setAssigned_to(String assigned_to) {
		this.assigned_to = assigned_to;
	}

	public String getWork_notes() {
		return work_notes;
	}

	public void setWork_notes(String work_notes) {
		this.work_notes = work_notes;
	}

	public String getComments_and_work_notes() {
		return comments_and_work_notes;
	}

	public void setComments_and_work_notes(String comments_and_work_notes) {
		this.comments_and_work_notes = comments_and_work_notes;
	}

	public String getCreated_by() {
		return created_by;
	}

	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}

	public String getCreated() {
		return created;
	}

	public void setCreated(String created) {
		this.created = created;
	}

	public String getUpdated_by() {
		return updated_by;
	}

	public void setUpdated_by(String updated_by) {
		this.updated_by = updated_by;
	}

	public String getUpdated() {
		return updated;
	}

	public void setUpdated(String updated) {
		this.updated = updated;
	}

	public String getCat_item() {
		return cat_item;
	}

	public void setCat_item(String cat_item) {
		this.cat_item = cat_item;
	}

	@Override
	public int compareTo(SCReqItem scReqItem) {

		int diff = 0;

		if (!number.equalsIgnoreCase(scReqItem.getNumber())) {

			diff = number.compareTo(scReqItem.getNumber());
		}

		return diff;
	}
}
