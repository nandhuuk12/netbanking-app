package com.myalert.model;

public class Link {

	public Link(String display_value) {
		super();
		this.display_value = display_value;
		this.link = "";
	}

	public Link() {

	}

	public Link(String display_value, String link) {
		super();
		this.display_value = display_value;
		this.link = link;
	}



	String display_value;
	String link;

	public String getDisplay_value() {
		return display_value;
	}
	public void setDisplay_value(String display_value) {
		this.display_value = display_value;
	}
	public String getLink() {
		return link;
	}
	public void setLink(String link) {
		this.link = link;
	}

}
