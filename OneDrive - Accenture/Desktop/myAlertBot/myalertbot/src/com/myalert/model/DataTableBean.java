package com.myalert.model;

import java.util.ArrayList;
import java.util.List;

public class DataTableBean {

	/*List<Fields> fieldList = new ArrayList<Fields>();*/

	 private String[] tableHeaders;
	 private List<String> tableHeaderList = new ArrayList<>();
	 private List<String[]> dynamicTableList =new ArrayList<>();
	 private List<String> dynamicFieldList = new ArrayList<>();
	 private int headerColumnCount;
	/*public void addData(String columnName, String columnValue){
		DataTableBean.Fields field = new DataTableBean.Fields();
		field.fieldName = columnName;
		field.fieldValue = columnValue;
		fieldList.add(field);
	}*/


	 public void addTableHeaders(String columnName, Integer index){
		 this.tableHeaderList.add(columnName);

	 }

	 public void addTableFieldData(String columnValue, Integer index){
		 this.dynamicFieldList.add(columnValue);

	 }


	 public void clearList(){
		 if(tableHeaderList.size()>0){
			 tableHeaderList.clear();
		 }
		 if(dynamicFieldList.size()>0){
			 dynamicFieldList.clear();
		 }
	 }
	 public String[] getTableHeaders(){
		 return  this.tableHeaderList.toArray(new String[tableHeaderList.size()]);
	 }



	 public int getHeaderColumnCount() {
		return headerColumnCount;
	}

	public void setHeaderColumnCount(int headerColumnCount) {
		this.headerColumnCount = headerColumnCount;
	}

	public void buildTableData(){
		 this.dynamicTableList.add(this.getFieldData());
		 this.dynamicFieldList.clear();
	 }

	 public List<String[]> getDynamicTableList(){
		 return this.dynamicTableList;
	 }

	 public String[] getFieldData(){
		 return  this.dynamicFieldList.toArray(new String[dynamicFieldList.size()]);
	 }



	/*public List<Fields> getTableRecord(){
		return fieldList;
	}


	public String getTableHeaders(){
		StringBuffer headers = new StringBuffer();
		for(Fields field :fieldList){
			if(headers.length() >0){
				headers.append(",");
			}
			headers.append(field.getFieldName());


		}
		return headers.toString();
	}*/
	/*public static class Fields {
		private String fieldName;
		private String fieldValue;
		public String getFieldName() {
			return fieldName;
		}
		public void setFieldName(String fieldName) {
			this.fieldName = fieldName;
		}
		public String getFieldValue() {
			return fieldValue;
		}
		public void setFieldValue(String fieldValue) {
			this.fieldValue = fieldValue;
		}




	}*/

}
