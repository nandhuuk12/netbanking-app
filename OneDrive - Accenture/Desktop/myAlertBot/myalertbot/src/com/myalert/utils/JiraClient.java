package com.myalert.utils;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.naming.AuthenticationException;

import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;

import com.Alert.Scheduler.IncidentTypeService;
import com.myalert.model.Incident;
import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientHandlerException;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.WebResource;

public class JiraClient implements IncidentTypeService {

	private static Map<String, String> map = new HashMap<>();
	private final static Logger logger = Logger.getLogger(JiraClient.class);

	/*
	 * public String createIssue(String createIssueData) {
	 * System.out.println("createIssueData : "+createIssueData); map =
	 * Configurations.GetConfig(); String tokenInput=map.get("jiraUser") + ":" +
	 * map.get("jiraToken"); System.out.println("tokenInput : "+tokenInput);
	 *
	 * String auth = new String(Base64.encode(tokenInput));
	 * System.out.println("auth : "+auth); String issueString = null; String issueId
	 * = null; try { issueString = invokePostMethod(auth, map.get("jiraIssueURL"),
	 * createIssueData); System.out.println(issueString);
	 * logger.info("createIssue : issueString : " + issueString); JSONObject
	 * issueObj = new JSONObject(issueString); issueId = issueObj.getString("key");
	 * } catch (AuthenticationException e) {
	 * logger.error("Exception in createIssue : " + e); } catch
	 * (ClientHandlerException e) { logger.error("Exception in createIssue : " + e);
	 * } catch (Exception e) { logger.error("Exception in createIssue : " + e); }
	 * System.out.println("Key:" + issueId); return issueId; }
	 *
	 */
	public String invokeGetMethod(String auth, String url) throws AuthenticationException, ClientHandlerException {
		try {
			Client client = Client.create();
			WebResource webResource = client.resource(url);
			System.out.println(url);
			logger.info("invokeGetMethod url : " + url);

			ClientResponse response = webResource.header("Authorization", "Basic " + auth)
					.header("Content-Type", "application/json").get(ClientResponse.class);
			int statusCode = response.getStatus();
			logger.info("invokeGetMethod statusCode  : " + statusCode);
			System.out.println(statusCode);
			if (statusCode == 401) {
				throw new AuthenticationException("Invalid Username or Password");
			}
			return response.getEntity(String.class);

		} catch (AuthenticationException e) {
			logger.error("Exception in getIssue : " + e);
		} catch (ClientHandlerException e) {
			logger.error("Exception in getIssue : " + e);
		} catch (Exception e) {
			logger.error("Exception in getIssue : " + e);
		}
		return null;
	}


	public String invokePythonGetMethod(String updatedDate, String assignmentGroups) {

		StringBuffer response = new StringBuffer();
        int statusCode=0;
        HttpURLConnection conn = null;
        DataOutputStream os = null;
		try {
			map = Configurations.GetConfig();
			String pythonUrl = map.get("pythonUrl");
			System.out.println(pythonUrl);
			String input = updatedDate+"|"+assignmentGroups;

            logger.info("input : "+input);
            System.out.println("input : "+input);

			logger.info("pythonUrl : " + pythonUrl);
            URL url = new URL(pythonUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.setRequestProperty("Content-Type", "application/json");

            os = new DataOutputStream(conn.getOutputStream());
            os.write(input.getBytes());
            os.flush();

            statusCode=conn.getResponseCode() ;

            if (statusCode!= 200) {
                throw new RuntimeException("Python API Failed : HTTP error code : "
                        + conn.getResponseCode());
            }
            else {

	            BufferedReader br = new BufferedReader(new InputStreamReader(
	                    (conn.getInputStream())));

	            System.out.println("Output from python .... \n");
	            logger.info("Output from python .... \n");
	            String line;

	            while ((line = br.readLine()) != null) {
	                System.out.println(response);
	                logger.info("python response :"+response);
	                response.append(line);
	                response.append('\r');
	            }
	            br.close();
            }

        } catch (MalformedURLException e) {
            e.printStackTrace();
        }catch (IOException e){
        	e.printStackTrace();
        }
		finally {
            assert conn != null;
            conn.disconnect();
        }

		return response.toString();

    }

	public int invokePythonPutMethod(String incidentId, String asingnee) {

		StringBuffer response = new StringBuffer();
        int statusCode=0;
        HttpURLConnection conn = null;
        DataOutputStream os = null;
		try {
			map = Configurations.GetConfig();
			String pythonUpdateUrl = map.get("pythonUpdateUrl");
			System.out.println(pythonUpdateUrl);
			String input = incidentId+"|"+asingnee;

            logger.info("input : "+input);
            System.out.println("input : "+input);

			logger.info("pythonUpdateUrl : " + pythonUpdateUrl);
            URL url = new URL(pythonUpdateUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.setRequestProperty("Content-Type", "application/json");

            os = new DataOutputStream(conn.getOutputStream());
            os.write(input.getBytes());
            os.flush();

            statusCode=conn.getResponseCode() ;

            if (statusCode!= 200) {
                throw new RuntimeException("Python API Failed : HTTP error code : "
                        + conn.getResponseCode());
            }
            else {

	            BufferedReader br = new BufferedReader(new InputStreamReader(
	                    (conn.getInputStream())));

	            System.out.println("Output from python .... \n");
	            logger.info("Output from python .... \n");
	            String line;

	            while ((line = br.readLine()) != null) {
	                System.out.println(response);
	                logger.info("python response :"+response);
	                response.append(line);
	                response.append('\r');
	            }
	            br.close();
            }

        } catch (MalformedURLException e) {
            e.printStackTrace();
        }catch (IOException e){
        	e.printStackTrace();
        }
		finally {
            assert conn != null;
            conn.disconnect();
        }

		return statusCode;

    }


	/*
	 * public String invokePostMethod(String auth, String url, String data) throws
	 * AuthenticationException, ClientHandlerException { Client client =
	 * Client.create(); WebResource webResource = client.resource(url);
	 * ClientResponse response = webResource.header("Authorization", "Basic " +
	 * auth) .header("Content-Type",
	 * "application/json;charset=UTF-8").post(ClientResponse.class, data); int
	 * statusCode = response.getStatus(); if (statusCode == 401) { throw new
	 * AuthenticationException("Invalid Username or Password"); } return
	 * response.getEntity(String.class); }
	 *
	 *
	 *
	 * public void invokeDeleteMethod(String auth, String url) throws
	 * AuthenticationException, ClientHandlerException { Client client =
	 * Client.create(); WebResource webResource = client.resource(url);
	 * ClientResponse response = webResource.header("Authorization", "Basic " +
	 * auth) .header("Content-Type",
	 * "application/json;charset=UTF-8").delete(ClientResponse.class); int
	 * statusCode = response.getStatus(); if (statusCode == 401) { throw new
	 * AuthenticationException("Invalid Username or Password"); }
	 *
	 * }
	 */

	public int updateJiraIssue(String incidentid, String assignee) {
		logger.info("Update JIRA Assignee Details");
		map = Configurations.GetConfig();
//		String tokenInput = map.get("jiraUser") + ":" + map.get("jiraToken");
		String tokenInput = map.get("jiraToken");
//		String auth = new String(Base64.encode(tokenInput));
		String commentUrl = map.get("jiraUpdateIssueURL") + "/" + incidentid + "/comment";
		String commentPayload = "{\"body\":\"Ticket is Assigned by MyAlertBot\"}";
		String assigneeUrl = map.get("jiraUpdateIssueURL") + "/" + incidentid + "/assignee";
		String assigneePayload = "{\"name\":\"" + assignee + "\"}";
		int statusCode = 0;
		try {
			statusCode = invokePutMethod(tokenInput, assigneeUrl, assigneePayload);
			//statusCode=invokePythonPutMethod(incidentid,assignee);
			if (statusCode == 200) {
				invokePutMethod(tokenInput, commentUrl, commentPayload);
			} else {
				logger.error("Issue in Updating Ticket");
			}

		} catch (AuthenticationException e) {
			logger.error("Exception in updateIssue : " + e);
		} catch (ClientHandlerException e) {
			logger.error("Exception in updateIssue : " + e);
		} catch (Exception e) {
			logger.error("Exception in updateIssue : " + e);
		}
		return statusCode;
		// return 200;

	}

	public int invokePutMethod(String auth, String url, String data)
			throws AuthenticationException, ClientHandlerException {
		Client client = Client.create();
		WebResource webResource = client.resource(url);
		ClientResponse response = webResource.header("Authorization", "Basic " + auth)
				.header("Content-Type", "application/json;charset=UTF-8").put(ClientResponse.class, data);
		int statusCode = response.getStatus();
		if (statusCode == 401) {
			throw new AuthenticationException("Invalid Username or Password");
		}
		return statusCode;
	}

	@Override
	public List<Incident> getIncidents(String snowFilterQuery) {

		List<Incident> incidents = new ArrayList<>();
		try {
			System.out.println("UpdatedJIRAIssueDetails : ");
			System.out.println(snowFilterQuery);
			logger.info("snowFilterQuery : " + snowFilterQuery);
			map = Configurations.GetConfig();
			String lastUpdatedTime = ServiceNow.getSnowLastQueryRuntime();
			DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
			ServiceNow.updateLastQueryRuntime(formatter.format(new Date(System.currentTimeMillis())));
			if (lastUpdatedTime == null) {
				lastUpdatedTime = formatter.format(new Date(System.currentTimeMillis()));
			}

			String issueFetchUrl = map.get("jiraIssueFetchURL") + "\"" + lastUpdatedTime + "\"";
			System.out.println(issueFetchUrl);
			logger.info("issueFetchUrl : " + issueFetchUrl);
			String assignmentGroupCustomField = "cf\\[12725\\]";
			// To Calculate the number of API calls required
			int batchSize = 50;
			// Convert the snowFilterQuery string into a list of strings
			List<String> filterList = Arrays.asList(snowFilterQuery.split(","));
			int totalCalls = 0;

			if (filterList.size() % 2 == 0) {
				totalCalls = filterList.size() / batchSize;
			} else {
				totalCalls = filterList.size() / batchSize + 1;
			}
			logger.info("totalCalls : " + totalCalls);
			for (int k = 0; k < totalCalls; k++) {
				int start = k * batchSize;
				int end = Math.min(start + batchSize, filterList.size());
				List<String> filters = filterList.subList(start, end);

				// Create the JIRA API request URL
				String jql = generateJQL(issueFetchUrl, assignmentGroupCustomField, filters);
				issueFetchUrl = issueFetchUrl + jql;
				System.out.println(issueFetchUrl);

				try {

					URL url = new URL(issueFetchUrl);
					URI uri = new URI(url.getProtocol(), url.getUserInfo(), url.getHost(), url.getPort(), url.getPath(),
							url.getQuery(), url.getRef());
					issueFetchUrl = uri.toASCIIString();
					logger.info("issueFetchUrl : " + issueFetchUrl);
				} catch (MalformedURLException e1) {
					e1.printStackTrace();
				} catch (URISyntaxException e) {
					e.printStackTrace();
				}
//				String tokenInput = map.get("jiraUser") + ":" + map.get("jiraToken");
				String tokenInput = map.get("jiraToken");
				logger.info("tokenInput : " + tokenInput);
				System.out.println("tokenInput : " + tokenInput);

//				String auth = new String(Base64.encode(tokenInput));
//				System.out.println("auth : " + auth);
				String responseString = null;
				JSONArray issues = null;
				try {
					//responseString = invokeGetMethod(tokenInput, issueFetchUrl);
					String assignGrp=filters.stream().map(filter -> "\"" + filter + "\"").collect(Collectors.joining(", "));
					responseString = invokePythonGetMethod(lastUpdatedTime,assignGrp) ;
					// update responseString with out hardcoded string
//					ObjectMapper objectMapper = new ObjectMapper();
//					File file = new File(
//							"C:/Users/samiksha.lokhande/Downloads/OFFICE/13. Sabadell MAB/myalertbot/Response_INC-12095.json");
					// Read JSON file into JsonNode object
//					responseString = objectMapper.readTree(file).toString();

					System.out.println(responseString);
					logger.info("getAllUpdatedJIRAIssueDetails : responseString : " + responseString);
					JSONObject response = new JSONObject(responseString);
					issues = new JSONArray(response.getString("issues"));
					String maxUpdatedDate = null;
					String maxCommentAuthor = null;
					for (int i = 0; i < issues.length(); i++) {
						Incident incident = new Incident();
						JSONObject issue = issues.getJSONObject(i);
						// setting JIRA Id
						incident.setNumber(issue.getString("key"));
						JSONObject fields = issue.getJSONObject("fields");

						if (!fields.isNull("comment")) {
							String newCommentCount = new JSONObject(fields.getString("comment")).get("total")
									.toString();
							incident.setCommentCount(newCommentCount);
						}

						JSONObject comment = fields.getJSONObject("comment");
						JSONArray comments = comment.getJSONArray("comments");

						for (int j = 0; j < comments.length(); j++) {
							JSONObject commentObj = comments.getJSONObject(j);
							String updatedDate = commentObj.getString("updated");
							String authorDisplayName = (String) new JSONObject(commentObj.getString("author"))
									.get("displayName");

							if (maxUpdatedDate == null || updatedDate.compareTo(maxUpdatedDate) > 0) {
								maxUpdatedDate = updatedDate;
								maxCommentAuthor = authorDisplayName;
							}
						}

						incident.setmaxUpdatedDate(
								Utility.getDateStringFromUTC(maxUpdatedDate, map.get("snowTimeZone")));
						incident.setCommentAuthor(maxCommentAuthor);

						// Setting Short description
						incident.setShort_description(fields.getString("summary"));

						if (!fields.isNull("priority")) {
							String newPriority = (String) new JSONObject(fields.getString("priority")).get("name");
							// Setting Issue Priority
							String priority = getPriority(newPriority);
							System.out.println("Severity Name: " + newPriority + ", Priority: " + priority);

							incident.setPriority(priority);
						}
						String openedBy = null;
						if (!fields.isNull("reporter")) {
							openedBy = (String) new JSONObject(fields.getString("reporter")).get("displayName");
						}
						// Setting openedBy
						incident.setOpened_by(openedBy);

						// Setting OpenedAt
						incident.setOpened_at(
								Utility.getDateStringFromUTC(fields.getString("created"), map.get("snowTimeZone")));
						// Setting UpdatedOn
						incident.setUpdated_on(
								Utility.getDateStringFromUTC(fields.getString("updated"), map.get("snowTimeZone")));
						// Setting incident_state

						String status = null;
						String validStatus = null;
						if (!fields.isNull("status")) {
							JSONObject statusCategory = fields.getJSONObject("status");
							if (statusCategory != null) {
								status = statusCategory.getString("name");
								validStatus = getValidStatus(status);
								System.out.println("Sub-Category: " + status + ", Valid Status: " + validStatus);

							}
						}
						incident.setIncident_state(validStatus);

						// Setting assignedGroup
						String assignedGroupCode = null;
						if (!fields.isNull("customfield_12725")) {
							assignedGroupCode = fields.getString("customfield_12725");
						}
						incident.setAssignedGroup(assignedGroupCode);

						// Setting assigned_to
						String assignedTo = "";
						if (!fields.isNull("assignee")) {
							assignedTo = (String) new JSONObject(fields.getString("assignee")).get("displayName");
						}
						incident.setAssigned_to(assignedTo);
						incident.setApplication("default");

						incidents.add(incident);

					}

				} catch (ClientHandlerException e) {
					logger.error("Exception in getIssue : " + e);
				} catch (Exception e) {
					logger.error("Exception in getIssue : " + e);
				}
				System.out.println("Key:");
			}

		} catch (Exception e) {
			logger.error("Exception in getIssue : " + e);
		}
		return incidents;

	}

	private static String generateJQL(String issueFetchUrl, String customField, List<String> filters) {
		StringBuilder jqlBuilder = new StringBuilder();
		jqlBuilder.append(" AND ").append(customField).append(" IN (");
		jqlBuilder.append(filters.stream().map(filter -> "\"" + filter + "\"").collect(Collectors.joining(", ")));
		jqlBuilder.append(")");
		jqlBuilder.append(
				"&fields=id,key,description,project,issuetype,status,created,updated,assignee,priority,summary,urgency,customfield_12725");
		return jqlBuilder.toString();
	}

	/*
	 * public void updateJiraIssue(String issueId, String priority, int count) {
	 * System.out.println("Update JIRA Priority Details"); AlertTicketDAOImpl
	 * alertTicketDAOImpl= new AlertTicketDAOImpl(); map =
	 * Configurations.GetConfig(); String tokenInput = map.get("jiraUser") + ":" +
	 * map.get("jiraToken"); String auth = new String(Base64.encode(tokenInput));
	 * String issueUpdateUrl = map.get("jiraIssueURL")+"/"+issueId; String
	 * updateIssueData = "{\"fields\":{\"customfield_12045\":{\"value\" :\""+
	 * priority + "\"}}}";
	 *
	 * try {
	 *
	 * invokePutMethod(auth, issueUpdateUrl, updateIssueData);
	 * alertTicketDAOImpl.updateAlertTicketDetails(issueId, priority, count);
	 *
	 * } catch (AuthenticationException e) {
	 * logger.error("Exception in updateIssue : " + e); } catch
	 * (ClientHandlerException e) { logger.error("Exception in updateIssue : " + e);
	 * } catch (Exception e) { logger.error("Exception in updateIssue : " + e); }
	 *
	 * }
	 */
	public static String getPriority(String severityName) {
		String priority = ""; // Default value if severity name doesn't match any condition

		if (severityName.equalsIgnoreCase("1 - BAJA") || severityName.equalsIgnoreCase("BAJA")
				|| severityName.equalsIgnoreCase("1-Baja (Mejora)")) {
			priority = "1";
		} else if (severityName.equalsIgnoreCase("2 - ALTA") || severityName.equalsIgnoreCase("ALTA")
				|| severityName.equalsIgnoreCase("2-Media")) {
			priority = "2";
		} else if (severityName.equalsIgnoreCase("3 - MEDIA") || severityName.equalsIgnoreCase("MEDIA")
				|| severityName.equalsIgnoreCase("3-Alta")) {
			priority = "3";
		} else if (severityName.equalsIgnoreCase("MUY ALTA") || severityName.equalsIgnoreCase("4-Muy Alta")) {
			priority = "4";
		} else if (severityName.equalsIgnoreCase("BLOQUEANTE")
				|| severityName.equalsIgnoreCase("5-Urgente (Bloqueante)")
				|| severityName.equalsIgnoreCase("Blocker")) {
			priority = "5";
		}

		return priority;
	}

	public static String getValidStatus(String subCategory) {
		String validStatus;

		if (subCategory.equalsIgnoreCase("Rechazada/Anulada") || subCategory.equalsIgnoreCase("Cancelled")
				|| subCategory.equalsIgnoreCase("Reassigned")) {
			validStatus = "Cancelled";
		} else if (subCategory.equalsIgnoreCase("Closed") || subCategory.equalsIgnoreCase("En Produccion")
				|| subCategory.equalsIgnoreCase("Cerrada")) {
			validStatus = "Closed";
		} else if (subCategory.equalsIgnoreCase("Resolved") || subCategory.equalsIgnoreCase("PDTE.IOP PRO")
				|| subCategory.equalsIgnoreCase("Resuelta") || subCategory.equalsIgnoreCase("Acceptance")) {
			validStatus = "Resolved";
		} else if (subCategory.equalsIgnoreCase("Backlog") || subCategory.equalsIgnoreCase("En Progreso")
				|| subCategory.equalsIgnoreCase("VALIDADA EN PRE") || subCategory.equalsIgnoreCase("VALIDADA INT")
				|| subCategory.equalsIgnoreCase("En Verificacion")
				|| subCategory.equalsIgnoreCase("En Verificaci�n Partner")
				|| subCategory.equalsIgnoreCase("PRUEBA INTEGRACION") || subCategory.equalsIgnoreCase("PDTE.IOP PRE")
				|| subCategory.equalsIgnoreCase("PRE") || subCategory.equalsIgnoreCase("Pending Approval")
				|| subCategory.equalsIgnoreCase("Pending Estimation") || subCategory.equalsIgnoreCase("To Do")
				|| subCategory.equalsIgnoreCase("PDTE. IOP INT") || subCategory.equalsIgnoreCase("En progreso")) {
			validStatus = "In Progress";
		} else if (subCategory.equalsIgnoreCase("Pendiente de Terceros")
				|| subCategory.equalsIgnoreCase("Pending from third parties")
				|| subCategory.equalsIgnoreCase("Pendiente de Informacion")
				|| subCategory.equalsIgnoreCase("More Info Required")
				|| subCategory.equalsIgnoreCase("Pending Others")) {
			validStatus = "Pending";
		} else if (subCategory.equalsIgnoreCase("New")) {
			validStatus = "New";
		} else if (subCategory.equalsIgnoreCase("Open") || subCategory.equalsIgnoreCase("Abierta")) {
			validStatus = "Open";
		} else {
			validStatus = "Unknown"; // Default value if subcategory doesn't match any condition
		}

		return validStatus;
	}

}
