package com.myalert.utils;

import java.io.IOException;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Collectors;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLContextBuilder;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.google.common.base.Strings;
import com.google.common.net.HttpHeaders;
import com.myalert.model.Incident;
import com.myalert.model.IncidentVO;
import com.myalert.model.SCReqItem;
import com.myalert.model.SCReqItemVO;
import com.myalert.model.SCTask;
import com.myalert.model.SCTaskVO;
import com.myalert.model.TaskSLA;
import com.myalert.model.TaskSLAVO;


public class ServiceNow {

	private final static Logger LOG = LoggerFactory.getLogger(ServiceNow.class);

	private  String vendorNames(){

		Map<String,String> mapConfig = Configurations.GetConfig();
		String vendorList  = mapConfig.get("servicenowVendorList");
		List<String> vendorsSysId = Arrays.asList(vendorList.split(","));
		String eQuery = "^ORassignment_group.u_vendor=";
		String eQueryWithSysId = vendorsSysId.stream()
				.map(eQuery::concat)
				.collect(Collectors.joining());

		return eQueryWithSysId.substring(3);
	}

	public List<Incident> getSnowIncidents(String host, String userName, String password, String uri, String timeZone)
			throws IOException, ParseException {

		CloseableHttpClient httpclient = null;
		CloseableHttpResponse response;

		LOG.info("Snow URL GET(getSnowIncidents  UPDATED) >> " + uri);
		ObjectMapper mapper;
		JSONObject obj;
		JSONArray jsonArray;

		final StringBuffer filter = new StringBuffer();

		List<IncidentVO> incidentList;
		List<Incident> incidents = new ArrayList<>();

		Incident incident;

		DateFormat sdf, dateFmt, time;
		Date dateTimeObj;
		String dateTime, date, hr, currentSnowQueryTime;
		StringEntity entity;
		HttpPost httpPost;

		try {
			httpclient = setAuthentication(host, userName, password);
			dateTime = getSnowLastQueryRuntime();
			if (dateTime == null) {
				dateTime = Utility.getCurrentSnowQueryTime(timeZone);
			}

//			String queryConstrain = mapConfig.get("snowQueryConstrain");
			sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			sdf.setTimeZone(TimeZone.getTimeZone(timeZone));
			dateTimeObj = sdf.parse(dateTime);

			dateFmt = new SimpleDateFormat("yyyy-MM-dd");
			time = new SimpleDateFormat("HH:mm:ss");
			dateFmt.setTimeZone(TimeZone.getTimeZone(timeZone));
			time.setTimeZone(TimeZone.getTimeZone(timeZone));

			date = dateFmt.format(dateTimeObj);
			hr = time.format(dateTimeObj);

			currentSnowQueryTime = Utility.getCurrentSnowQueryTime(timeZone);

			/**
			 * Changes for Roche
			 */
			LOG.info("STOP BEFORE 1");
			String ent = "{   \"header\": {\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\":\"SNOW\",\"reclimit\": 100," +
					"\"recoffset\": 10   },   \"content\": {     \"columnnames\": [       \"number\",       \"short_description\",       \"sys_id\"," +
					"\"business_service\",       \"opened_at\",       \"assignment_group\",       \"assignment_group.sys_id\",       \"description\", " +
					"\"priority\",       \"state\",       \"category\",       \"subcategory\",       \"assigned_to\",       \"updated\", " +
					"\"sys_updated_by\",       \"sys_updated_on\",       \"incident_state\", \"service_offering\",\"major_incident_state\",\"resolved_at\",\"closed_at\"],"
					+ "\"query\": \"sys_updated_on>=javascript:gs.dateGenerate('"
					+ date + "','" + hr
					+ "')^"+vendorNames()+"\",     \"tablename\": \"incident\"   } } ";
			LOG.info("strentity>>>:1" + ent);
			entity = new StringEntity(ent,ContentType.APPLICATION_JSON);
            LOG.info("entity>>>:1" + entity);
			System.out.println("entity>>>:1" + entity);
			LOG.info("STOP AFTER 1");
			String encoding = Base64.getEncoder().encodeToString((userName + ":" + password).getBytes("utf-8"));
			httpclient = setAuthentication(uri, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Basic " + encoding);

			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			httpPost.setEntity(entity);
			response = httpclient.execute(httpPost);

			//End of Roche change

			LOG.info(" Second response : "+response.getStatusLine().getStatusCode());

			System.out.println("response"+ response.toString());

			try {
				String responseBody = EntityUtils.toString(response.getEntity());
				LOG.info("\n----------------------" + dateTimeObj.toString() + "------------------------");

			    if (responseBody.indexOf("error") != 2) {

					mapper = new ObjectMapper();
					mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

					obj = new JSONObject(responseBody);
					//jsonArray = obj.getJSONArray("result");

					if(obj.has("result")&& ((JSONObject) obj.get("result")).has("data")){

						updateLastQueryRuntime(currentSnowQueryTime);

						jsonArray = ((JSONObject) obj.get("result")).getJSONArray("data");

						incidentList = mapper.readValue(jsonArray.toString(),
								TypeFactory.defaultInstance().constructCollectionType(List.class, IncidentVO.class));

						for (IncidentVO incidentvo : incidentList) {

							LOG.info(incidentvo.getNumber() + " ---- " + incidentvo.getSys_updated_on());

							incident = new Incident();
							incident.setSysId(incidentvo.getSys_id());
							incident.setNumber(incidentvo.getNumber());
							if(incidentvo.getOpened_at()!=null){
								incident.setOpened_at(Utility.getGMTDateString(incidentvo.getOpened_at().toString()));
							}
							else{
								incident.setOpened_at(Utility.getCurrentDatetime());
							}
							incident.setShort_description(incidentvo.getShort_description());
							incident.setDescription(incidentvo.getDescription());
							incident.setPriority(incidentvo.getPriority());
							incident.setSeverity(incidentvo.getSeverity());
							incident.setIncident_state(incidentvo.getIncident_state());
							incident.setApplication(incidentvo.getService_offering());
							if(incidentvo.getLocation()!=null){

								incident.setLocation(incidentvo.getLocation().getDisplay_value());
							}
							if(incidentvo.getSys_updated_on()!=null){
								incident.setUpdated_on(Utility.getGMTDateString(incidentvo.getSys_updated_on()));
							}
							else{
								incident.setUpdated_on(Utility.getCurrentDatetime());
							}
							incident.setLogged_at(Utility.getCurrentDatetime());

							if(incidentvo.getAssignment_group() !=null){

								incident.setAssignedGroup(incidentvo.getAssignment_group().getDisplay_value());
								incident.setU_categorization(incidentvo.getAssignment_group().getDisplay_value());
							}
							incident.setCorrelation_id(incidentvo.getCorrelation_id());
							if(incidentvo.getAssigned_to()!=null){

								incident.setAssigned_to(incidentvo.getAssigned_to().getDisplay_value());
							}

							if(incidentvo.getSys_updated_by()!=null){

								incident.setUpdatedBy(incidentvo.getSys_updated_by());
							}

							if (incidentvo.getMajor_incident_state()!=null){
								incident.setMajorIncidentState(incidentvo.getMajor_incident_state());
							}if (incidentvo.getClosed_at()!=null && !incidentvo.getClosed_at().equals("")){
								incident.setClosedAt(Utility.getGMTDateString(incidentvo.getClosed_at()));
							}if (!Strings.isNullOrEmpty(incidentvo.getResolved_at())){
								incident.setResolvedAt(Utility.getGMTDateString(incidentvo.getResolved_at()));
							}

							incidents.add(incident);
						}
					}else{

						LOG.info("Not a proper response from ServiceNow API");
					}

				}

				LOG.info("Incident Size : "+incidents.size());

			}catch(Exception e){

				LOG.error("Exception in getSnowIncidents method of ServiceNow : "+ e);
			}
			finally {
				response.close();
			}
		}catch(Exception re){

			LOG.error("Exception while retrieving incidents from SNOW : "+ re);
		}
		finally {
			httpclient.close();
		}

		return incidents;
	}


	public List<String> getOpenIncidents(String host, String userName, String password, String uri) throws Exception {

		CloseableHttpClient httpclient = null;
		CloseableHttpResponse response;

		ObjectMapper mapper;

		LOG.info("Snow URL GET (getClosedSnowIncidents UPDATED) >> " + uri);

		JSONObject obj;
		JSONArray jsonArray;

		List<IncidentVO> incidentList;
		List<String> incidents = new ArrayList<>();

		String responseBody;
		StringEntity entity;
		HttpPost httpPost;

		try {
			httpclient = setAuthentication(host, userName, password);
			String ent = "{\"header\": {\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\":\"SNOW\",\"reclimit\": 100,\"recoffset\": 10   },\"content\": {\"columnnames\": [\"number\",\"short_description\",\"sys_id\",\"business_service\",\"opened_at\", \"assignment_group\", \"assignment_group.sys_id\",\"description\",\"priority\",\"state\",\"category\",\"subcategory\",\"assigned_to\",\"updated\",\"updated_by\",\"sys_updated_on\",\"incident_state\", \"service_offering\"],"
					+ " \"query\": \""+vendorNames()+"^incident_state=1^ORincident_state=2^ORincident_state=3\",\"tablename\": \"incident\"} } ";


			entity = new StringEntity(ent,ContentType.APPLICATION_JSON);
			String encoding = Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(StandardCharsets.UTF_8));
			httpclient = setAuthentication(uri, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Basic " + encoding);

			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			httpPost.setEntity(entity);
			response = httpclient.execute(httpPost);

			try {

				responseBody = EntityUtils.toString(response.getEntity());
				if (responseBody.indexOf("error") != 2) {

					mapper = new ObjectMapper();
					mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

					obj = new JSONObject(responseBody);
					jsonArray = ((JSONObject) obj.get("result")).getJSONArray("data");

					incidentList = mapper.readValue(jsonArray.toString(),
							TypeFactory.defaultInstance().constructCollectionType(List.class, IncidentVO.class));

					incidents.addAll(incidentList.stream()
							.map(IncidentVO::getNumber)
							.collect(Collectors.toList()));
				}
				LOG.info("Incident Size : "+incidents.size());

			} catch(Exception e){
				throw new Exception("Exception in getOpenSnowIncidents method of ServiceNow : "+ e);
			}
			finally {
				response.close();
			}
		} catch(UnknownHostException une){
			throw new UnknownHostException("Not able to connect to Service Now"+ une);
		}catch(Exception e){
			throw new Exception("Exception in fetching incidents from ServiceNow"+ e);
		}
		finally {
			assert httpclient != null;
			httpclient.close();
		}
		return incidents;
	}


	public static void updateLastQueryRuntime(String lastUpdateTime) {

		DBUtil dbUtil = null;
		String qry = null;
		try {

			String snowUpdatedTime = getSnowLastQueryRuntime();
			dbUtil = new DBUtil();
			if (snowUpdatedTime != null) {
				qry = "update snow_query_detail set  maxLastUpdatedOn='" + lastUpdateTime + "'";

			} else {
				qry = "Insert into snow_query_detail(maxLastUpdatedOn) values('" + lastUpdateTime + "')";
			}

			dbUtil.executeUpdate(qry);

		} catch (Exception e) {
			LOG.error("Exception in UpdateLastQueryRuntime method of ServiceNow : " + e);
		} finally {
			dbUtil.closeConnection(null);
		}
	}

public static String getSnowLastQueryRuntime() {

	DBUtil dbUtil = null;
	ResultSet rss = null;
	String lastUpdatedTime = null;
	try {

		dbUtil = new DBUtil();
		String qry = "select  maxLastUpdatedOn from snow_query_detail";

		rss = dbUtil.executePreparedStatment(qry);

		while (rss.next()) {
			lastUpdatedTime = rss.getString(1);
		}


	}catch (Exception e) {
		LOG.error("Exception in UpdateLastQueryRuntime method of ServiceNow : "+ e);
	}finally{
		dbUtil.closeConnection(null);
	}
	return lastUpdatedTime;

}
//	private CloseableHttpClient setAuthentication(String host, String userName, String password) {
//		CredentialsProvider credsProvider = new BasicCredentialsProvider();
//
//		credsProvider.setCredentials(new AuthScope(new HttpHost(host)),
//				new UsernamePasswordCredentials(userName, password));
////		CloseableHttpClient httpclient = HttpClients.custom().setDefaultCredentialsProvider(credsProvider).build();
//		CloseableHttpClient httpclient = null;
//		LOG.info("ServiceNow > httpclient object is about to create.");
//		httpclient = HttpClients.custom().setDefaultCredentialsProvider(credsProvider).build();
//
//		LOG.info("ServiceNow > httpclient object is created.");
//		return httpclient;
//	}

	private static CloseableHttpClient setAuthentication(String host, String userName, String password) {
		CredentialsProvider credsProvider = new BasicCredentialsProvider();

		CloseableHttpClient httpclient = null;

		try {

			credsProvider.setCredentials(new AuthScope(new HttpHost(host)),
					new UsernamePasswordCredentials(userName, password));
			System.out.println("ServiceNowIntegrator > httpclient object is about to create.");

			HttpClientBuilder b = HttpClientBuilder.create();
			SSLContext sslContext = new SSLContextBuilder().loadTrustMaterial(null, new TrustStrategy() {
				@Override
				public boolean isTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
					return true;
				}
			}).build();
			b.setSslcontext(sslContext);
			HostnameVerifier hostnameVerifier = SSLConnectionSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER;
			SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext, hostnameVerifier);
			PoolingHttpClientConnectionManager connMgr = new PoolingHttpClientConnectionManager(RegistryBuilder
					.<ConnectionSocketFactory>create().register("http", PlainConnectionSocketFactory.getSocketFactory())
					.register("https", sslSocketFactory).build());
			b.setConnectionManager(connMgr);
			b.setDefaultCredentialsProvider(credsProvider);
			httpclient = b.build();

			System.out.println("ServiceNowIntegrator > httpclient object is created.");

		} catch (Exception e) {

			e.printStackTrace();
		}

		System.out.println(httpclient);
		return httpclient;
	}

	/**
	 * This method get data from SC_TASK table.
	 *
	 * @param host
	 * @param userName
	 * @param password
	 * @param uri
	 * @param snowFilterQuery
	 * @return
	 * @throws ParseException
	 * @throws UnknownHostException
	 * @throws Exception
	 */
	public List<SCTask> getSnowSCTask(String host, String userName, String password, String uri, String snowFilterQuery)
			throws ParseException, UnknownHostException, Exception {

		SCTask scTask = null;
		JSONObject obj = null;
		HttpGet httpget = null;
		ObjectMapper mapper = null;
		JSONArray jsonArray = null;
		CloseableHttpClient httpclient = null;
		CloseableHttpResponse response = null;
		final StringBuffer filter = new StringBuffer();

		List<SCTaskVO> scTaskList = new ArrayList<>();
		List<SCTask> scTasks = new ArrayList<>();

		try {
			String responseBody = "";
			httpclient = setAuthentication(host, userName, password);

			filter.append("assignment_groupIN");
			filter.append(snowFilterQuery);
			filter.append("^state=1^ORstate=2^ORstate=-5");

			LOG.info("Filter " + filter);
			uri = uri + "&sysparm_query=" + URLEncoder.encode(filter.toString(), "UTF-8");
			LOG.info("SC TASK URI [" + uri + "]");

			httpget = new HttpGet(uri);
			httpget.setHeader("Accept", "application/json");
			response = httpclient.execute(httpget);
			try {
				responseBody = EntityUtils.toString(response.getEntity());
				LOG.info("\n---Inside getSnowSCTasksParent----");

				if (responseBody.indexOf("error") != 2) {

					mapper = new ObjectMapper();
					mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

					obj = new JSONObject(responseBody);
					jsonArray = obj.getJSONArray("result");

					scTaskList = mapper.readValue(jsonArray.toString(),
							TypeFactory.defaultInstance().constructCollectionType(List.class, SCTaskVO.class));

					for (SCTaskVO scTaskVO : scTaskList) {
						scTask = new SCTask();

						scTask.setNumber(scTaskVO.getNumber());
						scTask.setShortDescription(scTaskVO.getShort_description());
						/*scTask.setAssignmentGroup(scTaskVO.getAssignment_group().getDisplay_value());
						scTask.setSysCreatedBy(scTaskVO.getSys_created_by());
						scTask.setSysCreatedOn(scTaskVO.getSys_created_on());
						scTask.setSysUpdatedOn(scTaskVO.getSys_updated_on());
						scTask.setParent(scTaskVO.getParent().getDisplay_value());
						scTask.setPriority(scTaskVO.getPriority());
						scTask.setDue_date(scTaskVO.getDue_date());
						scTask.setWork_notes(scTaskVO.getWork_notes());*/
						scTasks.add(scTask);
					}
				}
			} catch (Exception e) {

				LOG.error("Exception in getSnowSCTask method of ServiceNow : " + e.getStackTrace());

				throw new Exception("Exception in getSnowSCTask method of ServiceNow : " + e);
			} finally {
				response.close();
			}
		} catch (UnknownHostException une) {

			LOG.error("Not able to connect to Service Now : " + une);

			throw new UnknownHostException("Not able to connect to Service Now" + une);
		} catch (Exception e) {

			LOG.error("Exception in fetching sc_task from ServiceNow : " + e);

			throw new Exception("Exception in fetching sc_task from ServiceNow" + e);
		} finally {
			httpclient.close();
		}

		return scTasks;
	}

	/**
	 * This method get data from SC_REQ_ITEM table.
	 *
	 * @param host
	 * @param userName
	 * @param password
	 * @param uri
//	 * @param snowFilterQuery
	 * @return
	 * @throws ParseException
	 * @throws UnknownHostException
	 * @throws Exception
	 */
	public List<SCReqItem> getSnowSCReqItem(String parentId, String host, String userName, String password, String uri)
			throws ParseException, UnknownHostException, Exception {

		SCReqItem scReqItem = null;
		JSONObject obj = null;
		HttpGet httpget = null;
		ObjectMapper mapper = null;
		JSONArray jsonArray = null;
		CloseableHttpClient httpclient = null;
		CloseableHttpResponse response = null;
		final StringBuffer filter = new StringBuffer();
		List<SCReqItemVO> scReqItemList = new ArrayList<>();
		List<SCReqItem> scReqItems = new ArrayList<>();

		try {

			String responseBody = "";
			httpclient = setAuthentication(host, userName, password);
			filter.append("numberIN");
			filter.append(parentId);
			filter.append("^cat_item.name=Application Enhancement");
			filter.append("^ORDERBYnumber");

			LOG.info("Filter " + filter);
			uri = uri + "&sysparm_query=" + URLEncoder.encode(filter.toString(), "UTF-8");
			LOG.info("SC REQ ITEM URI [" + uri + "]");

			httpget = new HttpGet(uri);
			httpget.setHeader("Accept", "application/json");
			response = httpclient.execute(httpget);

			try {
				responseBody = EntityUtils.toString(response.getEntity());
				LOG.info("\n---Inside getSnowSCTasksParent----");

				if (responseBody.indexOf("error") != 2) {

					mapper = new ObjectMapper();
					mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

					obj = new JSONObject(responseBody);
					jsonArray = obj.getJSONArray("result");

					scReqItemList = mapper.readValue(jsonArray.toString(),
							TypeFactory.defaultInstance().constructCollectionType(List.class, SCReqItemVO.class));

					for (SCReqItemVO scReqItemVO : scReqItemList) {
						scReqItem = new SCReqItem();

						scReqItem.setNumber(scReqItemVO.getNumber());
						scReqItem.setShort_description(scReqItemVO.getShort_description());
						scReqItem.setAssignment_group(scReqItemVO.getAssignment_group());
						scReqItem.setState(scReqItemVO.getState());
						scReqItem.setPriority(scReqItemVO.getPriority());
						scReqItem.setAssigned_to(scReqItemVO.getAssigned_to());
						scReqItem.setWork_notes(scReqItemVO.getWork_notes());
						scReqItem.setComments_and_work_notes(scReqItemVO.getComments_and_work_notes());
						scReqItem.setCreated_by(scReqItemVO.getCreated_by());
						scReqItem.setCreated(scReqItemVO.getCreated());
						scReqItem.setUpdated_by(scReqItemVO.getUpdated_by());
						scReqItem.setUpdated(scReqItemVO.getUpdated());
						scReqItem.setCat_item(scReqItemVO.getCat_item().getDisplay_value());

						scReqItems.add(scReqItem);
					}
				}

			} catch (Exception e) {

				LOG.error("Exception in getOpenSnowIncidents method of ServiceNow : " + e);

				throw new Exception("Exception in getOpenSnowIncidents method of ServiceNow : " + e);
			} finally {
				response.close();
			}

		} catch (UnknownHostException une) {

			LOG.error("Not able to connect to Service Now : " + une);

			throw new UnknownHostException("Not able to connect to Service Now" + une);
		} catch (Exception e) {

			LOG.error("Exception in fetching sc_req_item from ServiceNow : " + e);

			throw new Exception("Exception in fetching sc_req_item from ServiceNow" + e);
		} finally {
			httpclient.close();
		}

		return scReqItems;
	}

	/**
	 * This method (getSRTask) get data from SC_TASK table for auto assignment.
	 *
	 * @param host
	 * @param userName
	 * @param password
	 * @param uri
	 * @return
	 * @throws ParseException
	 * @throws UnknownHostException
	 * @throws Exception
	 */
	public List<SCTask> getSRTask(String host, String userName, String password, String uri, String timeZone) throws ParseException, UnknownHostException, Exception {

		SCTask scTask;
		JSONObject obj;
		ObjectMapper mapper;
		JSONArray jsonArray;
		CloseableHttpClient httpclient = null;
		CloseableHttpResponse response;

		List<SCTaskVO> scTaskList;
		List<SCTask> scTasks = new ArrayList<>();

		DateFormat sdf, dateFmt, time;
		Date dateTimeObj;
		String dateTime, date, hr, currentSnowQueryTime;
		StringEntity entity;
		HttpPost httpPost;
		String responseBody;

		try {
			httpclient = setAuthentication(host, userName, password);
			dateTime = getSnowSRLastQueryRuntime();
			if (Strings.isNullOrEmpty(dateTime)) {
				dateTime = Utility.getCurrentSnowQueryTime(timeZone);
			}

			sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			sdf.setTimeZone(TimeZone.getTimeZone(timeZone));
			dateTimeObj = sdf.parse(dateTime);

			dateFmt = new SimpleDateFormat("yyyy-MM-dd");
			time = new SimpleDateFormat("HH:mm:ss");
			dateFmt.setTimeZone(TimeZone.getTimeZone(timeZone));
			time.setTimeZone(TimeZone.getTimeZone(timeZone));

			date = dateFmt.format(dateTimeObj);
			hr = time.format(dateTimeObj);

			currentSnowQueryTime = Utility.getCurrentSnowQueryTime(timeZone);
			String ent = "{   \"header\": {\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\":\"SNOW\"," +
					"\"reclimit\": 100,\"recoffset\": 10   },   \"content\": {     \"columnnames\": [       \"number\",       \"short_description\",       " +
					"\"opened_at\",       \"assignment_group\",       \"opened_at\",       \"request_item\",       \"due_date\",       \"description\",      " +
					" \"priority\",       \"state\",      \"sys_updated_by\", \"assigned_to\",      \"sys_updated_on\",  \"service_offering\",\"closed_at\"],"
					+ "     \"query\": \"sys_updated_on>=javascript:gs.dateGenerate('" + date + "','" + hr
					+ "')^"+vendorNames()+"\",     \"tablename\": \"sc_task\"   } } ";
			LOG.info("Query>>>:1" + ent);
			entity = new StringEntity(ent, ContentType.APPLICATION_JSON);

			LOG.info("entity>>>:1" + entity);
			System.out.println("entity>>>:1" + entity);

			String encoding = Base64.getEncoder().encodeToString((userName + ":" + password).getBytes("utf-8"));
			httpclient = setAuthentication(uri, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Basic " + encoding);

			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			httpPost.setEntity(entity);
			response = httpclient.execute(httpPost);
			try {
				responseBody = EntityUtils.toString(response.getEntity());
				LOG.info("\n---Inside getSnowSCTasksParent----");

				if (responseBody.indexOf("error") != 2) {

					mapper = new ObjectMapper();
					mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

					obj = new JSONObject(responseBody);


					jsonArray = ((JSONObject) obj.get("result")).getJSONArray("data");

					scTaskList = mapper.readValue(jsonArray.toString(),
							TypeFactory.defaultInstance().constructCollectionType(List.class, SCTaskVO.class));

					for (SCTaskVO scTaskVO : scTaskList) {
						scTask = new SCTask();

						scTask.setNumber(scTaskVO.getNumber());
						scTask.setShortDescription(scTaskVO.getShort_description());
						scTask.setOpenedAt(scTaskVO.getOpened_at());
						scTask.setAssignedTo(scTaskVO.getAssigned_to());
						scTask.setAssignmentGroup(scTaskVO.getAssignment_group());
						scTask.setSysUpdatedBy(scTaskVO.getSys_updated_by());

						if (scTaskVO.getSys_updated_on() != null && !scTaskVO.getSys_updated_on().equals("")) {
							scTask.setSysUpdatedOn(Utility.getGMTDateString(scTaskVO.getSys_updated_on()));
						} else {
							scTask.setSysUpdatedOn(Utility.getCurrentDatetime());
						}
						scTask.setParent(scTaskVO.getRequest_item());
						scTask.setPriority(scTaskVO.getPriority().substring(0,1));

						if (scTaskVO.getDue_date() != null && !scTaskVO.getDue_date().equals("")) {
							scTask.setDue_date(Utility.getGMTDateString(scTaskVO.getDue_date()));
						} else {
							scTask.setDue_date(Utility.getCurrentDatetime());
						}
						scTask.setState(scTaskVO.getState());
						scTask.setService_offering(scTaskVO.getService_offering());
						if (scTaskVO.getClosed_at() != null && !scTaskVO.getClosed_at().equals("")) {
							scTask.setClosed_at(Utility.getGMTDateString(scTaskVO.getClosed_at()));
						}

						scTasks.add(scTask);
					}

					updateSRLastQueryRuntime(currentSnowQueryTime);
				}
			} catch (Exception e) {

				LOG.error("Exception in getSRTask method of ServiceNow : " + Arrays.toString(e.getStackTrace()));

				throw new Exception("Exception in getSRTask method of ServiceNow : " + e);
			} finally {
				response.close();
			}
		} catch (UnknownHostException une) {

			LOG.error("getSRTask: Not able to connect to Service Now : " + une);

			throw new UnknownHostException("getSRTask: Not able to connect to Service Now" + une);
		} catch (Exception e) {

			LOG.error("getSRTask : Exception in fetching sc_task from ServiceNow : " + e);

			throw new Exception("getSRTask :Exception in fetching sc_task from ServiceNow" + e);
		} finally {
			assert httpclient != null;
			httpclient.close();
		}

		return scTasks;
	}

	public static void updateSRLastQueryRuntime(String lastUpdateTime) {

		DBUtil dbUtil = null;
		String qry;
		try {

			String snowUpdatedTime = getSnowSRLastQueryRuntime();
			dbUtil = new DBUtil();
			if (snowUpdatedTime != null) {
				qry = "update snow_sr_query_detail set  maxLastUpdatedOn='" + lastUpdateTime + "'";

			} else {
				qry = "Insert into snow_sr_query_detail(maxLastUpdatedOn) values('" + lastUpdateTime + "')";
			}

			dbUtil.executeUpdate(qry);

		} catch (Exception e) {
			LOG.error("Exception in updateSRLastQueryRuntime method of ServiceNow : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public static String getSnowSRLastQueryRuntime() {

		DBUtil dbUtil = null;
		ResultSet rss;
		String lastUpdatedTime = null;
		try {

			dbUtil = new DBUtil();
			String qry = "select  maxLastUpdatedOn from snow_sr_query_detail";

			rss = dbUtil.executePreparedStatment(qry);

			while (rss.next()) {
				lastUpdatedTime = rss.getString(1);
			}

		} catch (Exception e) {
			LOG.error("Exception in getSnowSRLastQueryRuntime method of ServiceNow : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
		return lastUpdatedTime;

	}

	public List<String> getOpenServiceRequests(String host, String userName, String password, String uri) throws Exception {

		CloseableHttpClient httpclient = null;
		CloseableHttpResponse response;

		ObjectMapper mapper;

		LOG.info("Snow URL GET (getOpenServiceRequests UPDATED) >> " + uri);

		JSONObject obj;
		JSONArray jsonArray;

		List<SCTaskVO> taskVOList;
		List<String> srRequests = new ArrayList<>();

		String responseBody;
		StringEntity entity;
		HttpPost httpPost;

		try {
			httpclient = setAuthentication(host, userName, password);
			String ent = "{\"header\": {\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\":\"SNOW\",\"reclimit\": 100,\"recoffset\": 10   },\"content\": {\"columnnames\": [\"number\",\"short_description\",\"sys_id\",\"business_service\",\"opened_at\", \"assignment_group\", \"assignment_group.sys_id\",\"description\",\"priority\",\"state\",\"category\",\"subcategory\",\"assigned_to\",\"updated\",\"updated_by\",\"sys_updated_on\",\"incident_state\", \"service_offering\"],"
					+ " \"query\": \""+vendorNames()+"^state=1^ORstate=2^ORstate=-5,^ORstate=11,^ORstate=12\",\"tablename\": \"sc_task\"} } ";


			entity = new StringEntity(ent,ContentType.APPLICATION_JSON);
			String encoding = Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(StandardCharsets.UTF_8));
			httpclient = setAuthentication(uri, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Basic " + encoding);

			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			httpPost.setEntity(entity);
			response = httpclient.execute(httpPost);

			try {

				responseBody = EntityUtils.toString(response.getEntity());
				if (responseBody.indexOf("error") != 2) {

					mapper = new ObjectMapper();
					mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

					obj = new JSONObject(responseBody);
					jsonArray = ((JSONObject) obj.get("result")).getJSONArray("data");

					taskVOList = mapper.readValue(jsonArray.toString(),
							TypeFactory.defaultInstance().constructCollectionType(List.class, SCTaskVO.class));

					srRequests.addAll(taskVOList.stream()
							.map(SCTaskVO::getNumber)
							.collect(Collectors.toList()));
				}
				LOG.info("Service Request Size : "+srRequests.size());

			} catch(Exception e){
				throw new Exception("Exception in getOpenServiceRequests method of ServiceNow : "+ e);
			}
			finally {
				response.close();
			}
		} catch(UnknownHostException une){
			throw new UnknownHostException("Not able to connect to Service Now"+ une);
		}catch(Exception e){
			throw new Exception("Exception in fetching service requests from ServiceNow"+ e);
		}
		finally {
			assert httpclient != null;
			httpclient.close();
		}
		return srRequests ;
	}


	public static List<TaskSLA> getSnowIncidentsResolutionSLA(String host, String userName, String password, String uri, String query) throws IOException {

		CloseableHttpClient httpclient = null;
		CloseableHttpResponse response;

		ObjectMapper mapper;
		JSONObject obj;
		JSONArray jsonArray;

		List<TaskSLAVO> taskSLAVOList;
		List<TaskSLA> taskSLAS = new ArrayList<>();


		StringEntity entity;
		HttpPost httpPost;

		try {

			String queryInput = query.concat("^slaLIKEResolution^stage!=cancelled");
			httpclient = setAuthentication(host, userName, password);
			String ent = "{   \"header\": {\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\":\"SNOW\",\"reclimit\": 100,\"recoffset\": 10   },   \"content\": {     \"columnnames\": [       \"business_time_left\",       \"business_percentage\",       \"business_duration\",       \"planned_end_time\",       \"sla\",       \"stage\",       \"task\",       \"start_time\",       \"schedule\",\"has_breached\"],"
					+ "     \"query\": \"task.numberINqueryInput\",     \"tablename\": \"task_sla\"   } } ";
			String request = ent.replace("queryInput",queryInput);
			LOG.info("post body" + request);
			entity = new StringEntity(request,ContentType.APPLICATION_JSON);
			String encoding = Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(StandardCharsets.UTF_8));
			httpclient = setAuthentication(uri, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Basic " + encoding);

			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			httpPost.setEntity(entity);
			response = httpclient.execute(httpPost);

			try {
				String responseBody = EntityUtils.toString(response.getEntity());
				LOG.info("response body" + responseBody);
				if (responseBody.indexOf("error") != 2) {

					mapper = new ObjectMapper();
					mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

					obj = new JSONObject(responseBody);
					jsonArray = ((JSONObject) obj.get("result")).getJSONArray("data");
					taskSLAVOList = mapper.readValue(jsonArray.toString(),
							TypeFactory.defaultInstance().constructCollectionType(List.class, TaskSLAVO.class));

					if (taskSLAVOList.size()>0){
						taskSLAVOList.forEach(taskSLAVO -> {
							if(taskSLAVO.getBusiness_percentage()!=null){

								taskSLAVO.setBusiness_percentage(taskSLAVO.getBusiness_percentage().replaceAll("'", "''"));
							}
							taskSLAS.add(TaskSLA.builder().businessDuration(taskSLAVO.getBusiness_duration())
									.businessPercentage(taskSLAVO.getBusiness_percentage())
									.businessTimeLeft(taskSLAVO.getBusiness_time_left())
									.plannedSLAEndTime(taskSLAVO.getPlanned_end_time())
									.schedule(taskSLAVO.getSchedule())
									.sla(taskSLAVO.getSla())
									.startTime(taskSLAVO.getStart_time())
									.state(taskSLAVO.getStage())
									.taskNumber(taskSLAVO.getTask())
									.breached(taskSLAVO.getHas_breached())
									.build());
						});
					}
				}
			}catch(Exception e){

				LOG.error("Exception in getSnowIncidentsResolutionSLA method of ServiceNow : "+ e);
			}
			finally {
				response.close();
			}
		}catch(Exception re){

			LOG.error("Exception while retrieving incidents SLA from SNOW : "+ re);
		}
		finally {
			assert httpclient != null;
			httpclient.close();
		}
		return taskSLAS;
	}

}
