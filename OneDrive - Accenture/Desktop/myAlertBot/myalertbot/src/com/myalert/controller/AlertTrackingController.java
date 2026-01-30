package com.myalert.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import com.myalert.biz.SLAAlertBizManagerImpl;
import com.myalert.model.Incident;
import com.myalert.model.OpenIncidentsResponse;
import com.myalert.model.SLAIncidentsRequest;

import net.bootsfaces.component.dataTable.DataTable;

@ManagedBean
@ViewScoped
public class AlertTrackingController implements Serializable {

	private static final long serialVersionUID = 4894754767553834955L;

	private List<Incident> incidents = new ArrayList<>();

	private List<Incident> openIncidents = new ArrayList<>();

	private Integer  currentPage=1;
	private Integer firstPage =0;
	private  Integer limit=99;
    private  Integer offset=0;
    private  Integer count=0;
    private Integer endLimit = 0;
    private Integer page=1;
    private Integer totalPages=1;

    private boolean soundAlert=false;



	public Integer getEndLimit() {
		return endLimit;
	}


	public void setEndLimit(Integer endLimit) {
		this.endLimit = endLimit;
	}


	public void setLimit(Integer limit) {
		this.limit = limit;
	}


	public void setOffset(Integer offset) {
		this.offset = offset;
	}


	public void setCount(Integer count) {
				this.count = count;
	}


	public List<Incident> getOpenIncidents() {

		return this.openIncidents;
	}


	public void setOpenIncidents(List<Incident> openIncidents) {
		this.openIncidents = openIncidents;
	}


	public List<Incident> getIncidents() {

		return incidents;
	}


	public void setIncidents(List<Incident> incidents) {
		this.incidents = incidents;
	}

	public Integer getLimit() {
		return limit;
	}


	public Integer getOffset() {
		return offset;
	}


	public Integer getCount() {
		return count;
	}


	public Integer getCurrentPage() {
		return currentPage;
	}


	public void setCurrentPage(Integer currentPage) {
		this.currentPage = currentPage;
	}


	public Integer getFirstPage() {
		return firstPage;
	}


	public void setFirstPage(Integer firstPage) {
		this.firstPage = firstPage;
	}




	public boolean isSoundAlert() {
		return soundAlert;
	}


	public void setSoundAlert(boolean soundAlert) {
		this.soundAlert = soundAlert;
	}


	@PostConstruct
	public void init() {
		try {
			/*SLAIncidentsRequest request = constructSLARequest();
			fetchIncidents(request);*/
		} catch (Exception e) {
			e.printStackTrace();
		}
	}


	private SLAIncidentsRequest constructSLARequest() {
		SLAIncidentsRequest request = new SLAIncidentsRequest();
		request.setOffset(offset);
		request.setLimit(limit);
		request.setCount(count);
		return request;
	}


	public void fetchIncidentList(){
		System.out.println("FetchIncidentList called");
		SLAIncidentsRequest request = constructSLARequest();
		request.setOffset(offset+limit);
		fetchIncidents(request);

	}


	private void fetchIncidents( SLAIncidentsRequest request) {
		SLAAlertBizManagerImpl slaAlertBizManagerImpl = new SLAAlertBizManagerImpl();
		OpenIncidentsResponse response = slaAlertBizManagerImpl.getOpenIncidentList(request);
		setIncidents( response.getIncidentList());
		soundAlert = response.getAlertSound();
		this.count = response.getIncidentList().size();
		 int fromIndex = (this.page - 1) * this.limit;
		 setOpenIncidents(this.incidents.subList(fromIndex, Math.min(fromIndex + this.limit, incidents.size())));
		 this.offset = fromIndex + 1;
		 this.endLimit = this.offset + this.limit;
			if(this.endLimit > this.count){

				this.endLimit = this.count;
			}
		/*this.page = Math.floorDiv()
		this.count = response.getIncidentList().size();
		this.limit = request.getLimit();
		this.offset = request.getOffset()+ 1;
		this.endLimit = this.offset + this.limit;
		if(this.endLimit > this.count){

			this.endLimit = this.count;
		}*/


	}
	/*public void getOpenViewIncidents(){
		if(!this.incidents.isEmpty()){
			if(this.offset >= this.count ){
				this.offset = 0;

				fetchIncidentList();

			}
			this.offset = this.offset + this.limit;
			this.openIncidents = incidents.subList(this.offset,38);
			this.count = incidents.size();
			this.endLimit = this.offset + this.limit;

			if(this.endLimit > this.count){

				this.endLimit = this.count;
			}
		}
	}
	*/
	public void  getPage() {

		if(this.offset >= this.count || this.count == this.endLimit){
			this.offset = 0;
			this.page=1;
			//fetchIncidentList();
		}else {
			this.page= this.page+1;
		}
	    int fromIndex = (this.page - 1) * this.limit;
	    if(this.incidents.size() < fromIndex){
	        this.openIncidents = Collections.EMPTY_LIST;
	    }
	    this.offset = fromIndex + 1;

	    this.openIncidents = this.incidents.subList(fromIndex, Math.min(fromIndex + this.limit, incidents.size()));
	    this.endLimit = this.offset + this.limit;
		if(this.endLimit > this.count){

			this.endLimit = this.count;
		}
	    // toIndex exclusive

	}

	/*
	 private void calculatePages() {
		    if (this.limit > 0) {
		      // calculate how many pages there are
		      if (this.incidents.size() % this.limit == 0) {
		        this.totalPages = this.incidents.size() / this.limit;
		      } else {
		        this.totalPages = (this.incidents.size()  / this.limit) + 1;
		      }
		    }
		  }
*/
	public void setPageDataTable() {
	    final DataTable d = (DataTable) FacesContext.getCurrentInstance().getViewRoot()
	        .findComponent("form1:tbl");
	    int first = 1;

	    System.out.println("Rows "+d.getRows());
	    System.out.println("Rows Count"+d.getRowCount());
	  System.out.println("Page Length "+  d.getPageLength());
	  System.out.println("Row First "+  d.getFirst());
	  System.out.println("Row Index"+d.getRowIndex());
	  int offset = firstPage + d.getPageLength();
	  if(firstPage == 0 && offset < d.getRowCount()){
		  setFirstPage(d.getPageLength() +1);
		  d.setFirst(d.getPageLength() +1);
		  currentPage++;

	  }else if(offset <=d.getRowCount()){
		  firstPage = firstPage + d.getPageLength();
		  d.setFirst(firstPage);

		  currentPage++;
	  } else{
		  firstPage = 0;
		  d.setFirst(firstPage);
		  currentPage= 1;
	  }
	  System.out.println("currentPage "+currentPage);
	}
}
