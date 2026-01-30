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
@RequestMapping("/tqaresolutorservice")
public class TicketQualityResolutor {
	private final static Logger logger = Logger.getLogger(TicketQualityResolutor.class);

    @RequestMapping(value = "/tqaSendIncidents", method = RequestMethod.POST)
    public String processIssues(@RequestBody String issuesJson) {
        String status = "SUCCESS";
        try {
        	List<IssueDetails> issueDetailsList = new ArrayList<>();
            JSONArray issuesArray = new JSONArray(issuesJson);

            for (int i = 0; i < issuesArray.length(); i++) {
                JSONObject issue = issuesArray.getJSONObject(i);
                String issueKey = issue.getString("issueKey");
                String resolver = issue.getString("resolver");

                IssueDetails issueDetails = new IssueDetails(issueKey, resolver);
                issueDetailsList.add(issueDetails);
            }

            insertIssueDetails(issueDetailsList);
        } catch (Exception e) {
            logger.error("Exception while processing issues: " + e.getMessage());
            status = "FAILED";
        }
        return status;
    }


    public void insertIssueDetails(List<IssueDetails> issueDetailsList) {

        DBUtil dbUtil = null;
        Statement statement;

        try {

            if (issueDetailsList.size() > 0) {
                dbUtil = new DBUtil();
                statement = dbUtil.getStatement();

                if (statement != null) {
                	String truncateQuery = "TRUNCATE TABLE TQA_RESOLVER";
			        statement.executeUpdate(truncateQuery);
                    for (IssueDetails issueDetails : issueDetailsList) {
                        String insertqry = "INSERT INTO TQA_RESOLVER(`Key`, Resolver) VALUES('"
                                + issueDetails.getNumber() + "','" + issueDetails.getResolver() + "')";

                        System.out.println("Invoking API with query: " + insertqry);
                        logger.info("Insert Query: " + insertqry);
                        System.out.println(insertqry);
                        statement.addBatch(insertqry);
                    }

					statement.executeBatch();
					System.out.println("API invoked successfully!");

				}
			}

		} catch (Exception e) {

			logger.error("Exception in insertIssueDetails:  : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

    @RequestMapping(value = "/fetchincdetails", method = RequestMethod.GET)
    public String fetchIncidentDetailsAsJson() {
        DBUtil dbUtil = null;
        Statement statement;
        ResultSet resultSet = null;
        List<IssueDetails> issueDetailsList = new ArrayList<>();

        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();

            String query = "SELECT `Key`, Resolver FROM TQA_RESOLVER";
            resultSet = statement.executeQuery(query);

            while (resultSet.next()) {
            	IssueDetails details = new IssueDetails();
                details.setNumber(resultSet.getString("Key"));
                details.setResolver(resultSet.getString("Resolver"));
                issueDetailsList.add(details);
            }

            Gson gson = new Gson();
            return gson.toJson(issueDetailsList);
        } catch (Exception e) {
            logger.error("Exception in fetchIncidentDetailsAsJson : " + e);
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


    public class IssueDetails {
        private String number;
        private String resolver;

        // Constructors
        public IssueDetails() {}

        public IssueDetails(String number, String resolver) {
            this.number = number;
            this.resolver = resolver;
        }

        // Getter methods
        public String getNumber() {
            return number;
        }

        public String getResolver() {
            return resolver;
        }

        // Setter methods
        public void setNumber(String number) {
            this.number = number;
        }

        public void setResolver(String resolver) {
            this.resolver = resolver;
        }
    }



}
