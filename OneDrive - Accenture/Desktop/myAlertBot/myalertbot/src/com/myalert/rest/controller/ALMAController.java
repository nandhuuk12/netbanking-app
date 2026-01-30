package com.myalert.rest.controller;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.myalert.utils.DBUtil;

@RestController
@RequestMapping("/almaextraction")
public class ALMAController {
    private final static Logger logger = Logger.getLogger(ALMAController.class);

    @RequestMapping(value = "/senddata", method = RequestMethod.POST)
    public String sendALMA(@RequestBody String datas) {
        String status = "SUCCESS";
        try {
            List<ALMA> almaList = new ArrayList<ALMA>();
            datas = "{\"data\":" + datas + "}";
            logger.info("sendALMA: " + datas);
            System.out.println("sendALMA: " + datas);
            JSONObject jsonObj = new JSONObject(datas);
            String response_datas = jsonObj.getString("data");
            JSONArray response = new JSONArray(response_datas);
            System.out.println("size of Data " + response.length());
            JSONObject Obj;
            for (int i = 0; i < response.length(); i++) {
                ALMA alma1 = new ALMA();
                Obj = (JSONObject) response.get(i);

                // Mapping the new fields
				alma1.setfileName(Obj.getString("fileName")); //
                alma1.setEnterpriseID(Obj.getString("EnterpriseID"));
                alma1.setWpID(Obj.getString("WpID"));
                alma1.setJournalDate(Obj.getString("JournalDate"));
                alma1.setWeek(Obj.getString("Week"));
                alma1.setTraceabilityParent(Obj.getString("TraceabilityParent"));
                alma1.setTraceability(Obj.getString("Traceability"));
                alma1.setXReferenceParent(Obj.getString("xreferenceparent"));
                alma1.setXReference(Obj.getString("xreference"));
                alma1.setHeadline(Obj.getString("Headline"));
                alma1.setRecordTypeId(Obj.getString("RecordTypeId"));
                alma1.setTeam(Obj.getString("Team"));
                alma1.setDomain(Obj.getString("Domain"));
                alma1.setSubDomain(Obj.getString("SubDomain"));
                alma1.setDossier(Obj.getString("Dossier"));
                alma1.setWbs(Obj.getString("Wbs"));
                alma1.setJournalEffort(Obj.getString("JournalEffort"));
                alma1.setSubmittedOn(Obj.getString("SubmittedOn"));
                alma1.setOvertime(Obj.getString("Overtime"));
                alma1.setActualWork(Obj.getString("ActualWork"));
                alma1.setJournalCost(Obj.getString("JournalCost"));
                alma1.setComments(Obj.getString("Comments"));
                alma1.setLocation(Obj.getString("location"));
                alma1.setCustom1(Obj.getString("Custom1"));
                alma1.setCustom2(Obj.getString("Custom2"));
                alma1.setCustom3(Obj.getString("Custom3"));
                alma1.setReleaseId(Obj.getString("releaseid"));
                alma1.setProjectPlanId(Obj.getString("projectplanid"));
                alma1.setYearMonthActualFinish(Obj.getString("YearMonth_ActualFinish"));

                almaList.add(alma1);
            }
            insertalmaData(almaList);
        } catch (Exception e) {
            logger.error(e.getMessage());
            status = "FAILED";
        }
        return status;
    }

    public void insertalmaData(List<ALMA> almaList) {
        DBUtil dbUtil = null;
        Statement statement;
        try {
            if (almaList.size() > 0) {
                dbUtil = new DBUtil();
                statement = dbUtil.getStatement();
                if (statement != null) {
                    for (ALMA alma1 : almaList) {
                        String insertqry = "INSERT INTO ALMA(fileName, EnterpriseID, WpID, JournalDate, Week, TraceabilityParent, Traceability, XReferenceParent, XReference, Headline, RecordTypeId, Team, Domain, SubDomain, Dossier, Wbs, JournalEffort, SubmittedOn, Overtime, ActualWork, JournalCost, Comments, Location, Custom1, Custom2, Custom3, ReleaseId, ProjectPlanId, YearMonth_ActualFinish) "
                                + "VALUES('"
								+ alma1.getfileName() + "','"
                                + alma1.getEnterpriseID() + "','"
                                + alma1.getWpID() + "','"
                                + alma1.getJournalDate() + "','"
                                + alma1.getWeek() + "','"
                                + alma1.getTraceabilityParent() + "','"
                                + alma1.getTraceability() + "','"
                                + alma1.getXReferenceParent() + "','"
                                + alma1.getXReference() + "','"
                                + alma1.getHeadline() + "','"
                                + alma1.getRecordTypeId() + "','"
                                + alma1.getTeam() + "','"
                                + alma1.getDomain() + "','"
                                + alma1.getSubDomain() + "','"
                                + alma1.getDossier() + "','"
                                + alma1.getWbs() + "','"
                                + alma1.getJournalEffort() + "','"
                                + alma1.getSubmittedOn() + "','"
                                + alma1.getOvertime() + "','"
                                + alma1.getActualWork() + "','"
                                + alma1.getJournalCost() + "','"
                                + alma1.getComments() + "','"
                                + alma1.getLocation() + "','"
                                + alma1.getCustom1() + "','"
                                + alma1.getCustom2() + "','"
                                + alma1.getCustom3() + "','"
                                + alma1.getReleaseId() + "','"
                                + alma1.getProjectPlanId() + "','"
                                + alma1.getYearMonthActualFinish() + "')";

                        System.out.println("Invoking API with query: " + insertqry);
                        logger.info("Insert Query: " + insertqry);
                        statement.addBatch(insertqry);
                    }
                    statement.executeBatch();
                    System.out.println("API invoked successfully!");
                }
            }
        } catch (Exception e) {
            logger.error("Exception in insertalmaData  : " + e);
        } finally {
            assert dbUtil != null;
            dbUtil.closeConnection(null);
        }
    }

    @RequestMapping(value = "/fetchdata", method = RequestMethod.GET)
    public String fetchALMADetailsAsJson() {
        DBUtil dbUtil = null;
        Statement statement;
        ResultSet resultSet = null;
        List<ALMA> almaDetailsList = new ArrayList<>();
        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();
            String query = "SELECT fileName, EnterpriseID, WpID, JournalDate, Week, TraceabilityParent, Traceability, XReferenceParent, XReference, Headline, RecordTypeId, Team, Domain, SubDomain, Dossier, Wbs, JournalEffort, SubmittedOn, Overtime, ActualWork, JournalCost, Comments, Location, Custom1, Custom2, Custom3, ReleaseId, ProjectPlanId, YearMonth_ActualFinish FROM alma";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                ALMA details = new ALMA();
				details.setfileName(resultSet.getString("fileName"));
                details.setEnterpriseID(resultSet.getString("EnterpriseID"));
                details.setWpID(resultSet.getString("WpID"));
                details.setJournalDate(resultSet.getString("JournalDate"));
                details.setWeek(resultSet.getString("Week"));
                details.setTraceabilityParent(resultSet.getString("TraceabilityParent"));
                details.setTraceability(resultSet.getString("Traceability"));
                details.setXReferenceParent(resultSet.getString("XReferenceParent"));
                details.setXReference(resultSet.getString("XReference"));
                details.setHeadline(resultSet.getString("Headline"));
                details.setRecordTypeId(resultSet.getString("RecordTypeId"));
                details.setTeam(resultSet.getString("Team"));
                details.setDomain(resultSet.getString("Domain"));
                details.setSubDomain(resultSet.getString("SubDomain"));
                details.setDossier(resultSet.getString("Dossier"));
                details.setWbs(resultSet.getString("Wbs"));
                details.setJournalEffort(resultSet.getString("JournalEffort"));
                details.setSubmittedOn(resultSet.getString("SubmittedOn"));
                details.setOvertime(resultSet.getString("Overtime"));
                details.setActualWork(resultSet.getString("ActualWork"));
                details.setJournalCost(resultSet.getString("JournalCost"));
                details.setComments(resultSet.getString("Comments"));
                details.setLocation(resultSet.getString("Location"));
                details.setCustom1(resultSet.getString("Custom1"));
                details.setCustom2(resultSet.getString("Custom2"));
                details.setCustom3(resultSet.getString("Custom3"));
                details.setReleaseId(resultSet.getString("ReleaseId"));
                details.setProjectPlanId(resultSet.getString("ProjectPlanId"));
                details.setYearMonthActualFinish(resultSet.getString("YearMonth_ActualFinish"));
                almaDetailsList.add(details);
            }
            Gson gson = new Gson();
            return gson.toJson(almaDetailsList);
        } catch (Exception e) {
            logger.error("Exception in fetchALMADetailsAsJson : " + e);
            return null;
        } finally {
            if (resultSet != null) {
                try {
                    resultSet.close();
                } catch (Exception e) {
                    logger.error("Exception closing ResultSet: " + e);
                }
            }
        }
    }

    @RequestMapping(value = "/deletedata", method = RequestMethod.GET)
    public void deleteALMA() {
        DBUtil dbUtil = null;
        Statement statement;
        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();
            if (statement != null) {
                String deleteQuery = "DELETE FROM alma";
                statement.executeUpdate(deleteQuery);
                System.out.println("API invoked successfully!");
            }

        } catch (Exception e) {
            logger.error("Exception in insertalmaData  : " + e);
        } finally {
            assert dbUtil != null;
            dbUtil.closeConnection(null);
        }
    }


    public class ALMA {
        // New fields
		private String fileName;
		private String EnterpriseID;
		private String WpID;
		private String JournalDate;
		private String Week;
		private String TraceabilityParent;
		private String Traceability;
		private String xreferenceparent;
		private String xreference;
		private String Headline;
		private String RecordTypeId;
		private String Team;
		private String Domain;
		private String SubDomain;
		private String Dossier;
		private String Wbs;
		private String JournalEffort;
		private String SubmittedOn;
		private String Overtime;
		private String ActualWork;
		private String JournalCost;
		private String Comments;
		private String location;
		private String Custom1;
		private String Custom2;
		private String Custom3;
		private String releaseid;
		private String projectplanid;
		private String YearMonth_ActualFinish;

		
		public ALMA() {
		this.fileName = "-";	
		this.EnterpriseID = "-";
		this.WpID = "-";
		this.JournalDate = "-";
		this.Week = "-";
		this.TraceabilityParent = "-";
		this.Traceability = "-";
		this.xreferenceparent = "-";
		this.xreference = "-";
		this.Headline = "-";
		this.RecordTypeId = "-";
		this.Team = "-";
		this.Domain = "-";
		this.SubDomain = "-";
		this.Dossier = "-";
		this.Wbs = "-";
		this.JournalEffort = "-";
		this.SubmittedOn = "-";
		this.Overtime = "-";
		this.ActualWork = "-";
		this.JournalCost = "-";
		this.Comments = "-";
		this.location = "-";
		this.Custom1 = "-";
		this.Custom2 = "-";
		this.Custom3 = "-";
		this.releaseid = "-";
		this.projectplanid = "-";
		this.YearMonth_ActualFinish = "-";
		}

        // Getter and Setter methods for all fields
		public String getfileName() {
			return fileName;
		}

		public void setfileName(String fileName) {
			this.fileName = fileName;
		}
		
        public String getEnterpriseID() {
            return EnterpriseID;
        }

        public void setEnterpriseID(String EnterpriseID) {
            this.EnterpriseID = EnterpriseID;
        }

        public String getWpID() {
            return WpID;
        }

        public void setWpID(String WpID) {
            this.WpID = WpID;
        }

        public String getJournalDate() {
            return JournalDate;
        }

        public void setJournalDate(String JournalDate) {
            this.JournalDate = JournalDate;
        }

        public String getWeek() {
            return Week;
        }

        public void setWeek(String Week) {
            this.Week = Week;
        }

        public String getTraceabilityParent() {
            return TraceabilityParent;
        }

        public void setTraceabilityParent(String TraceabilityParent) {
            this.TraceabilityParent = TraceabilityParent;
        }

        public String getTraceability() {
            return Traceability;
        }

        public void setTraceability(String Traceability) {
            this.Traceability = Traceability;
        }

        public String getXReferenceParent() {
            return xreferenceparent;
        }

        public void setXReferenceParent(String xreferenceparent) {
            this.xreferenceparent = xreferenceparent;
        }

        public String getXReference() {
            return xreference;
        }

        public void setXReference(String xreference) {
            this.xreference = xreference;
        }

        public String getHeadline() {
            return Headline;
        }

        public void setHeadline(String Headline) {
            this.Headline = Headline;
        }

        public String getRecordTypeId() {
            return RecordTypeId;
        }

        public void setRecordTypeId(String RecordTypeId) {
            this.RecordTypeId = RecordTypeId;
        }

        public String getTeam() {
            return Team;
        }

        public void setTeam(String Team) {
            this.Team = Team;
        }

        public String getDomain() {
            return Domain;
        }

        public void setDomain(String Domain) {
            this.Domain = Domain;
        }

        public String getSubDomain() {
            return SubDomain;
        }

        public void setSubDomain(String SubDomain) {
            this.SubDomain = SubDomain;
        }

        public String getDossier() {
            return Dossier;
        }

        public void setDossier(String Dossier) {
            this.Dossier = Dossier;
        }

        public String getWbs() {
            return Wbs;
        }

        public void setWbs(String Wbs) {
            this.Wbs = Wbs;
        }

        public String getJournalEffort() {
            return JournalEffort;
        }

        public void setJournalEffort(String JournalEffort) {
            this.JournalEffort = JournalEffort;
        }

        public String getSubmittedOn() {
            return SubmittedOn;
        }

        public void setSubmittedOn(String SubmittedOn) {
            this.SubmittedOn = SubmittedOn;
        }

        public String getOvertime() {
            return Overtime;
        }

        public void setOvertime(String Overtime) {
            this.Overtime = Overtime;
        }

        public String getActualWork() {
            return ActualWork;
        }

        public void setActualWork(String ActualWork) {
            this.ActualWork = ActualWork;
        }

        public String getJournalCost() {
            return JournalCost;
        }

        public void setJournalCost(String JournalCost) {
            this.JournalCost = JournalCost;
        }

        public String getComments() {
            return Comments;
        }

        public void setComments(String Comments) {
            this.Comments = Comments;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public String getCustom1() {
            return Custom1;
        }

        public void setCustom1(String Custom1) {
            this.Custom1 = Custom1;
        }

        public String getCustom2() {
            return Custom2;
        }

        public void setCustom2(String Custom2) {
            this.Custom2 = Custom2;
        }

        public String getCustom3() {
            return Custom3;
        }

        public void setCustom3(String Custom3) {
            this.Custom3 = Custom3;
        }

        public String getReleaseId() {
            return releaseid;
        }

        public void setReleaseId(String releaseid) {
            this.releaseid = releaseid;
        }

        public String getProjectPlanId() {
            return projectplanid;
        }

        public void setProjectPlanId(String projectplanid) {
            this.projectplanid = projectplanid;
        }

        public String getYearMonthActualFinish() {
            return YearMonth_ActualFinish;
        }

        public void setYearMonthActualFinish(String YearMonth_ActualFinish) {
            this.YearMonth_ActualFinish = YearMonth_ActualFinish;
        }
    }

   
}



