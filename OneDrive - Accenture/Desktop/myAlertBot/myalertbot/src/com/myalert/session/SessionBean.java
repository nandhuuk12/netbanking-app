package com.myalert.session;

import java.io.File;
import java.io.Serializable;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.SessionScoped;

import org.primefaces.model.StreamedContent;

import com.myalert.model.LoginBean;

@ManagedBean
@SessionScoped
public class SessionBean implements Serializable {

	private static final long serialVersionUID = -6936437386740358197L;

	@ManagedProperty(value = "#{loginBean}")
	LoginBean loginBean;

	private StreamedContent file;

	private File files;

	@PostConstruct
	public void init(){
		loginBean = new LoginBean();
	}

	public LoginBean getLoginBean() {
		return loginBean;
	}

	public void setLoginBean(LoginBean loginBean) {
		this.loginBean = loginBean;
	}

	public StreamedContent getFile() {
		return file;
	}

	public void setFile(StreamedContent file) {
		this.file = file;
	}

	public File getFiles() {
		return files;
	}

	public void setFiles(File files) {
		this.files = files;
	}


}
