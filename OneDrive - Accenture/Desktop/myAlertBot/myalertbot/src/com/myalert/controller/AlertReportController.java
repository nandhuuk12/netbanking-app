package com.myalert.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.el.ELContext;
import javax.el.ExpressionFactory;
import javax.el.ValueExpression;
import javax.faces.application.Application;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.html.HtmlOutputText;
import javax.faces.component.html.HtmlPanelGroup;
import javax.faces.context.FacesContext;

import com.myalert.DAOImpl.AlertReportDAOImpl;
import com.myalert.model.DataTableBean;
import com.myalert.utils.Configurations;

import net.bootsfaces.component.dataTable.DataTable;
import net.bootsfaces.component.dataTableColumn.DataTableColumn;

@ManagedBean
@RequestScoped
public class AlertReportController implements Serializable {

	private static final long serialVersionUID = 4894754767553834955L;

	private String filterBy;
	private String filterValue;
	private Map<String, HtmlPanelGroup> map = new HashMap<>();
	private String[] keys;
	private List<String[]> dynamicTableList = new ArrayList<>();
	private Map<String, String> filterOptions = new HashMap<>();
	private HtmlPanelGroup dynamicDataTableGroup;
	private DynamicTable dynamicTable = new DynamicTable();

	public Map<String, HtmlPanelGroup> getMap() {
		return map;
	}

	private Map<String, List<String[]>> dynamicTableReport = new HashMap<>();

	public void setMap(Map<String, HtmlPanelGroup> map) {
		this.map = map;
	}

	public String[] getKeys() {
		return keys;
	}

	public void setKeys(String[] keys) {
		this.keys = keys;
	}

	public Map<String, List<String[]>> getDynamicTableReport() {
		return dynamicTableReport;
	}

	public void setDynamicTableReport(Map<String, List<String[]>> dynamicTableReport) {
		this.dynamicTableReport = dynamicTableReport;
	}

	public List<String[]> getDynamicTableList() {
		return dynamicTableList;
	}

	public void setDynamicTableList(List<String[]> dynamicTableList) {
		this.dynamicTableList = dynamicTableList;
	}

	public DynamicTable getDynamicTable() {
		return dynamicTable;
	}

	public void setDynamicTable(DynamicTable dynamicTable) {
		this.dynamicTable = dynamicTable;
	}

	DataTable dt;

	public String getFilterBy() {
		return filterBy;
	}

	public void setFilterBy(String filterBy) {
		this.filterBy = filterBy;
	}

	public String getFilterValue() {
		return filterValue;
	}

	public void setFilterValue(String filterValue) {
		this.filterValue = filterValue;
	}



	public Map<String, String> getFilterOptions() {
		return filterOptions;
	}

	public void setFilterOptions(Map<String, String> filterOptions) {
		this.filterOptions = filterOptions;
	}

	@PostConstruct
	public void init() {
		try {
			filterOptions = Configurations.getReportsConfigNames();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void getFilterReport() {

		AlertReportDAOImpl alertReportDao = new AlertReportDAOImpl();
		System.out.println("filterValue " + filterValue);
		System.out.println("filterBy " + filterBy);
		String[] tableHeaders;
		Map<String, DataTableBean> list = new HashMap<>();

		list = alertReportDao.generateReport(filterBy, filterValue);

		// Map<String,String> configMap =
		// Configurations.getDisplayNamesConfig();
		dynamicTableList.clear();
		FacesContext fc = FacesContext.getCurrentInstance();
		ELContext elCtx = fc.getELContext();

		Application application = fc.getApplication();
		ExpressionFactory ef = application.getExpressionFactory();
		int count = 0;
		int columns =0;

		keys = new String[list.size()];
		for (String key : list.keySet()) {
			DynamicTable dynamicReport = new DynamicTable();
			dynamicReport.setDynamicTableData(list.get(key).getDynamicTableList());
			dynamicTable.addTableData(key, list.get(key).getDynamicTableList());
			keys[count] = key;

			List<String[]> s = dynamicTableReport.get(key);

			// alertReportController
			dynamicTableList.addAll(list.get(key).getDynamicTableList());
			tableHeaders = list.get(key).getTableHeaders();
			DataTable dynamicDataTable = new DataTable();
			ValueExpression ve = ef.createValueExpression(elCtx,
					"#{alertReportController.dynamicTable.getTableData(alertReportController.keys[" + count + "])}",
					List.class);
			dynamicDataTable.setValueExpression("value", ve);
			dynamicDataTable.setVar("dynamicRow");
			dynamicDataTable.setStyle("font-size:10px;");
			columns =list.get(key).getHeaderColumnCount();
			for (int i = 0; i < tableHeaders.length; i++) {
				DataTableColumn column = new DataTableColumn();
				dynamicDataTable.getChildren().add(column);

				HtmlOutputText header = new HtmlOutputText();
				header.setValue(tableHeaders[i]);
				column.setHeader(header);
				HtmlOutputText output = new HtmlOutputText();
				ve = ef.createValueExpression(elCtx, "#{dynamicRow[" + i + "]}", String.class);
				output.setValueExpression("value", ve);
				column.getChildren().add(output);
			}

			dynamicDataTableGroup = new HtmlPanelGroup();
			dynamicDataTableGroup.getChildren().add(dynamicDataTable);
			count++;
			map.put(key, dynamicDataTableGroup);

			/*
			 * ELContext elc = fc.getELContext(); for (String key :
			 * list.keySet()) {
			 *
			 * List<DataTableBean> tableDataList = list.get(key); DataTable dt =
			 * new DataTable();
			 *
			 *
			 * DataTableColumn cl = new DataTableColumn(); cl.setHeader(header);
			 * for(DataTableBean tableData: tableDataList){ Row subColRow = new
			 * Row(); List<Fields> fields = tableData.getTableRecord(); String
			 * tableHeaders[] = tableData.getTableHeaders().split(",");
			 * for(String field :tableHeaders){ DataTableColumn column = new
			 * DataTableColumn(); UIOutput header = new UIOutput();
			 * header.setValue(configMap.getOrDefault(field, field));
			 * column.getFacets().put("header", header);
			 * subColRow.getChildren().add(column); ValueExpression valueExp =
			 * ef.createValueExpression(configMap.getOrDefault(field, field),
			 * Object.class);
			 *
			 * //.createValueExpression(elc, "#{mydata.data" + i + "}",
			 * Object.class);
			 *
			 *
			 * column.setValueExpression("value", valueExp);
			 * dt.getChildren().add(subColRow);
			 *
			 * }
			 */
			// dt.getChildren().add(subColRow);


		}

	}
	/*
	 * for(List<TableData> tableData : list.values()){ for(TableData table
	 * :tableData){ List<Fields> fieldLst = table.getTableRecord(); Row row =
	 * new Row();
	 *
	 * for(Fields field : fieldLst){
	 *
	 * } HtmlOutputText output =
	 * (HtmlOutputText)application.createComponent(HtmlOutputText.COMPONENT_TYPE
	 * ); output.setValue(table);
	 *
	 *
	 *
	 * }
	 *
	 * }
	 */
	/*
	 * HtmlOutputText output =
	 * (HtmlOutputText)application.createComponent(HtmlOutputText.COMPONENT_TYPE
	 * );
	 *
	 * ExpressionFactory ef = application.getExpressionFactory(); ELContext elc
	 * = fc.getELContext();
	 *
	 * System.out.println(list.keySet().size()); return "";
	 */

	public static class DynamicTable implements Serializable {

		private String key;

		Map<String, List<String[]>> tableDataMap = new HashMap<>();

		public void addTableData(String key, List<String[]> data) {
			this.key = key;
			tableDataMap.put(key, data);

		}

		public List<String[]> getTableData(String key) {

			return tableDataMap.get(key);

		}

		List<String[]> dynamicTableData = new ArrayList<>();

		public List<String[]> getDynamicTableData() {
			return dynamicTableData;
		}

		public void setDynamicTableData(List<String[]> dynamicTableData) {
			this.dynamicTableData = dynamicTableData;
		}

	}

	public static void main(String a[]) {
		AlertReportDAOImpl alertReportDao = new AlertReportDAOImpl();
		List<String[]> dynamicTableList1 = new ArrayList<>();
		String[] tableHeaders;

		Map<String, DataTableBean> list = alertReportDao.generateReport("Assignment Group","ACN-L2-SAP-EDI");
		Map<String, String> configMap; // Configurations.getDisplayNamesConfig();
		// dynamicTableList1.clear();
		FacesContext fc = FacesContext.getCurrentInstance();
		ELContext elCtx = fc.getELContext();

		Application application = fc.getApplication();
		ExpressionFactory ef = application.getExpressionFactory();
		for (String key : list.keySet()) {
			// dynamicTableList.clear();
			dynamicTableList1.addAll(list.get(key).getDynamicTableList());
			tableHeaders = list.get(key).getTableHeaders();
			DataTable dynamicDataTable = new DataTable();
			ValueExpression ve = ef.createValueExpression(elCtx, "#{alertReportController.dynamicTableList}",
					List.class);
			dynamicDataTable.setValueExpression("value", ve);
			dynamicDataTable.setVar("dynamicRow");
			dynamicDataTable.setStyle("font-size:10px;");

			for (int i = 0; i < dynamicTableList1.get(0).length; i++) {
				DataTableColumn column = new DataTableColumn();
				dynamicDataTable.getChildren().add(column);

				HtmlOutputText header = new HtmlOutputText();
				header.setValue(tableHeaders[i]);
				column.setHeader(header);

				HtmlOutputText output = new HtmlOutputText();
				ve = ef.createValueExpression(elCtx, "#{dynamicRow[" + i + "]}", String.class);
				output.setValueExpression("value", ve);
				column.getChildren().add(output);

			}
			HtmlPanelGroup dynamicDataTableGroup1;
			dynamicDataTableGroup1 = new HtmlPanelGroup();
			dynamicDataTableGroup1.getChildren().add(dynamicDataTable);

			/*
			 * ELContext elc = fc.getELContext(); for (String key :
			 * list.keySet()) {
			 *
			 * List<DataTableBean> tableDataList = list.get(key); DataTable dt =
			 * new DataTable();
			 *
			 *
			 * DataTableColumn cl = new DataTableColumn(); cl.setHeader(header);
			 * for(DataTableBean tableData: tableDataList){ Row subColRow = new
			 * Row(); List<Fields> fields = tableData.getTableRecord(); String
			 * tableHeaders[] = tableData.getTableHeaders().split(",");
			 * for(String field :tableHeaders){ DataTableColumn column = new
			 * DataTableColumn(); UIOutput header = new UIOutput();
			 * header.setValue(configMap.getOrDefault(field, field));
			 * column.getFacets().put("header", header);
			 * subColRow.getChildren().add(column); ValueExpression valueExp =
			 * ef.createValueExpression(configMap.getOrDefault(field, field),
			 * Object.class);
			 *
			 * //.createValueExpression(elc, "#{mydata.data" + i + "}",
			 * Object.class);
			 *
			 *
			 * column.setValueExpression("value", valueExp);
			 * dt.getChildren().add(subColRow);
			 *
			 * }
			 */
			// dt.getChildren().add(subColRow);

			/*
			 * Map<String,List<DataTableBean>> list1 =
			 * alertReportDao.getReportByAssignmentGroup("ACN-L2-SAP-CLM");
			 * System.out.println("list1" + list1.keySet().size()); for (String
			 * key : list1.keySet()) { System.out.println("Key "+ key);
			 * List<DataTableBean> tableDataList = list1.get(key);
			 * for(DataTableBean tableData: tableDataList){ List<Fields> fields
			 * = tableData.getTableRecord(); String tableHeaders[] =
			 * tableData.getTableHeaders().split(","); for(String field
			 * :tableHeaders){
			 *
			 * System.out.println("field."+configMap.getOrDefault(field, field)
			 * +" "+ field); }
			 */

		}

	}

}
