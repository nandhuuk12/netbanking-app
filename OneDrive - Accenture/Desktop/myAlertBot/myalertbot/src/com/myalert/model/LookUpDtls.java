package com.myalert.model;

import java.io.Serializable;

public class LookUpDtls implements Serializable {

	private static final long serialVersionUID = 3438335313749477822L;

	private String lookupName;
	private String lookupValue;
	private String lookupDatatype;


	public LookUpDtls(String lookupName, String lookupValue, String lookupDatatype) {
		super();
		this.lookupName = lookupName;
		this.lookupValue = lookupValue;
		this.lookupDatatype = lookupDatatype;
	}
	public LookUpDtls() {
		super();
	}
	public String getLookupName() {
		return lookupName;
	}
	public void setLookupName(String lookupName) {
		this.lookupName = lookupName;
	}
	public String getLookupValue() {
		return lookupValue;
	}
	public void setLookupValue(String lookupValue) {
		this.lookupValue = lookupValue;
	}
	public String getLookupDatatype() {
		return lookupDatatype;
	}
	public void setLookupDatatype(String lookupDatatype) {
		this.lookupDatatype = lookupDatatype;
	}

}
