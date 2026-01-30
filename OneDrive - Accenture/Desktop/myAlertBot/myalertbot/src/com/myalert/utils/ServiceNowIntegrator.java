package com.myalert.utils;

import static com.google.common.net.HttpHeaders.AUTHORIZATION;
import static org.apache.http.entity.ContentType.APPLICATION_JSON;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.CloseableHttpResponse;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ServiceNowIntegrator {

	private final static Logger LOG = LoggerFactory.getLogger(ServiceNowIntegrator.class);

	public int assignIncidents(String host, String userName, String password, String uri, String assignee, String incidentNumber)
			throws Exception{

		CloseableHttpClient httpclient = null;
		HttpPost httpPost = null;
		CloseableHttpResponse response = null;

		StringEntity entity = null;

		String inProgress = "In Progress";

		int statusCode = 0;

		try{
			String encoding = java.util.Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
			httpclient = setAuthentication(host, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(AUTHORIZATION, "Basic " + encoding);
			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			String postRequest;

			postRequest = "{\"header\":{\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\": \"SNOW\" }, \"content\":"
					+ " { \"number\":\"" + incidentNumber + "\", \"work_notes\":\"In order to improve our service and help you as quickly as possible, we informed the corresponding support engineer via mobile phone and the ticket has been automatically assigned. The support engineer will get back to you swiftly.\", "
					+ "\"assigned_to\":\"" + assignee + "\",\"status\": \"In-Progress\"}}";


			LOG.info("payload data: " + postRequest);

			entity = new StringEntity(postRequest,ContentType.APPLICATION_JSON);
			httpPost.setEntity(entity);

			response = httpclient.execute(httpPost);

			statusCode = response.getStatusLine().getStatusCode();

			LOG.info(" Second response : "+response.getStatusLine().getStatusCode());

			BufferedReader rd = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));

			StringBuffer result = new StringBuffer();
			String line = "";
			while ((line = rd.readLine()) != null) {
				result.append(line);
			}

			LOG.info("response result: "+ result.toString());

		}catch (UnknownHostException une) {

			LOG.error("Not able to connect to ServiceNow In ServiceNowIntegrator : " + une.getLocalizedMessage(), une);

			throw new UnknownHostException("Not able to connect to ServiceNow In ServiceNowIntegrator :" + une);
		} catch (Exception e) {

			LOG.error("Exception in assigning incidents in ServiceNow : " + e.getLocalizedMessage(), e);

			throw new Exception("Exception in assigning incidents in ServiceNow :" + e);
		} finally {
			httpclient.close();
		}

		return statusCode;
	}

	private CloseableHttpClient setAuthentication(String host, String userName, String password) {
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

	public int assignServiceRequest(String host, String userName, String password, String uri, String assignee, String taskNumber)
			throws Exception{

		CloseableHttpClient httpclient = null;
		HttpPost httpPost;
		CloseableHttpResponse response;
		StringEntity entity;

		int statusCode;

		try{
			String encoding = java.util.Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
			httpclient = setAuthentication(host, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(AUTHORIZATION, "Basic " + encoding);
			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			String postRequest;
			postRequest = "{\"header\":{\"transactionid\": \"1235\",	\"sourcesystemid\": \"ACCEN\",\"targetsystemid\": \"SNOW\" }, \"content\":"
					+ " { \"number\":\"" + taskNumber + "\", \"work_notes\":\"In order to improve our service and help you as quickly as possible, the ticket has been automatically assigned to the right support engineer. The engineer will get back to you swiftly.\", "
					+ "\"assigned_to\":\"" + assignee + "\",\"state\": \"2\"}}";

			LOG.info("payload data: " + postRequest);

			entity = new StringEntity(postRequest,ContentType.APPLICATION_JSON);
			httpPost.setEntity(entity);

			response = httpclient.execute(httpPost);

			statusCode = response.getStatusLine().getStatusCode();

			LOG.info(" Second response : "+response.getStatusLine().getStatusCode());

			BufferedReader rd = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));

			StringBuilder result = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				result.append(line);
			}

			LOG.info("response result: "+ result.toString());

		}catch (UnknownHostException une) {

			LOG.error("Not able to connect to ServiceNow In ServiceNowIntegrator : " + une.getLocalizedMessage(), une);

			throw new UnknownHostException("Not able to connect to ServiceNow In ServiceNowIntegrator :" + une);
		} catch (Exception e) {

			LOG.error("Exception in assigning service requests in ServiceNow : " + e.getLocalizedMessage(), e);

			throw new Exception("Exception in assigning service requests in ServiceNow :" + e);
		} finally {
			httpclient.close();
		}

		return statusCode;
	}

	public int assignPredictedAssignmentGroup(String host, String userName, String password, String uri, String incidentNumber, String assignmentGrp)
			throws Exception{

		CloseableHttpClient httpclient = null;
		HttpPost httpPost = null;
		CloseableHttpResponse response = null;

		StringEntity entity = null;

		int statusCode;

		try{

			String encoding = java.util.Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
			httpclient = setAuthentication(host, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(AUTHORIZATION, "Basic " + encoding);
			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			String postRequest;

			postRequest = "{\"header\":{\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\": \"SNOW\" }, \"content\":"
					+ " { \"number\":\"" + incidentNumber + "\",  "
					+ "\"assignment_group\":\""+assignmentGrp+"\"}}";


			LOG.info("Assignment group update payload data: " + postRequest);

			entity = new StringEntity(postRequest,ContentType.APPLICATION_JSON);
			httpPost.setEntity(entity);

			response = httpclient.execute(httpPost);

			statusCode = response.getStatusLine().getStatusCode();

			LOG.info("Assignment group update second response : "+response.getStatusLine().getStatusCode());

			BufferedReader rd = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));

			StringBuffer result = new StringBuffer();
			String line = "";
			while ((line = rd.readLine()) != null) {
				result.append(line);
			}

			LOG.info("Assignment group update response result: "+ result.toString());

		}catch (UnknownHostException une) {

			LOG.error("Not able to connect to ServiceNow In ServiceNowIntegrator : " + une);

			throw new UnknownHostException("Not able to connect to ServiceNow In ServiceNowIntegrator :" + une);
		} catch (Exception e) {

			LOG.error("Exception in assigning incidents in ServiceNow : " + e);

			throw new Exception("Exception in assigning incidents in ServiceNow :" + e);
		} finally {
			httpclient.close();
		}

		return statusCode;
	}

	public int createIncident(String host, String userName, String password, String uri, String caller_id,String description, String serviceOffering,String assignmentGroup,String urgency,String impact) throws Exception{

		CloseableHttpClient httpclient = null;
		HttpPost httpPost;
		CloseableHttpResponse response;

		StringEntity entity;
		String request;

		int statusCode;
		String desc = description.replace("\\","\\\\");

		try{
			request = "{\"header\": {\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\":\"SNOW\"},\"content\": {\"caller_id\":\""+caller_id+"\",\"short_description\":\""+desc+"\"," +
					"\"description\":\""+ desc +"\",\"assignment_group\":\""+assignmentGroup+"\",\"service_offering\":\""+serviceOffering+"\",\"urgency\":\""+urgency+"\", \"impact\":\""+impact+"\", \"contact_type\":\"Email\"}}";
			entity = new StringEntity(request,APPLICATION_JSON);

			String encoding = java.util.Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(StandardCharsets.UTF_8));

			httpclient = setAuthentication(host, userName, password);

			httpPost = new HttpPost(uri);

			httpPost.setHeader(AUTHORIZATION, "Basic " + encoding);
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));

			httpPost.setEntity(entity);

			response = httpclient.execute(httpPost);

			statusCode = response.getStatusLine().getStatusCode();

			BufferedReader rd = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));

			StringBuilder result = new StringBuilder();
			String line;

			while ((line = rd.readLine()) != null) {
				result.append(line);
			}

			System.out.println("result"+ result.toString());

		}catch (UnknownHostException une) {

			LOG.error("Not able to connect to ServiceNow In ServiceNowIntegrator : " + une);

			throw new UnknownHostException("Not able to connect to ServiceNow In ServiceNowIntegrator :" + une);
		} catch (Exception e) {

			LOG.error("Exception in creating incidents in ServiceNow : " + e);

			throw new Exception("Exception in creating incidents in ServiceNow :" + e);
		} finally {
			assert httpclient != null;
			httpclient.close();
		}

		return statusCode;
	}

	public int updateIncComments(String host, String userName, String password, String uri, String id, String comments)
			throws Exception{

		CloseableHttpClient httpclient = null;
		HttpPost httpPost;
		CloseableHttpResponse response;
		StringEntity entity;
		int statusCode;

		try{
			String encoding = java.util.Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
			httpclient = setAuthentication(host, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(AUTHORIZATION, "Basic " + encoding);
			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			String postRequest;

			postRequest = "{\"header\":{\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\": \"SNOW\" }, \"content\":"
					+ " { \"number\":\"" + id + "\", \"work_notes\":\""+comments+"\"}}";

			LOG.info("payload data: " + postRequest);

			entity = new StringEntity(postRequest,ContentType.APPLICATION_JSON);
			httpPost.setEntity(entity);

			response = httpclient.execute(httpPost);

			statusCode = response.getStatusLine().getStatusCode();

			LOG.info(" Second response : "+response.getStatusLine().getStatusCode());

			BufferedReader rd = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));

			StringBuffer result = new StringBuffer();
			String line;
			while ((line = rd.readLine()) != null) {
				result.append(line);
			}

			LOG.info("response result: "+ result);

		}catch (UnknownHostException une) {

			LOG.error("Not able to connect to ServiceNow In ServiceNowIntegrator : " + une.getLocalizedMessage(), une);

			throw new UnknownHostException("Not able to connect to ServiceNow In ServiceNowIntegrator :" + une);
		} catch (Exception e) {

			LOG.error("Exception in updating work notes in incident in ServiceNow : " + e.getLocalizedMessage(), e);

			throw new Exception("Exception in updating work notes in incident in ServiceNow :" + e);
		} finally {
			assert httpclient != null;
			httpclient.close();
		}

		return statusCode;

	}

	public int changeAssignmentGroupAndAssignIncident(String host, String userName, String password, String uri, String assignee, String incidentNumber,String assignmentGroup)
			throws Exception{

		CloseableHttpClient httpclient = null;
		HttpPost httpPost;
		CloseableHttpResponse response;

		StringEntity entity;

		int statusCode;

		try{
			String encoding = java.util.Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
			httpclient = setAuthentication(host, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(AUTHORIZATION, "Basic " + encoding);
			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			String postRequest;

			 postRequest = "{\"header\":{\"transactionid\": \"1235\",\"sourcesystemid\": \"ACCEN\",\"targetsystemid\": \"SNOW\" }, \"content\":"
					+ " { \"number\":\"" + incidentNumber + "\", \"work_notes\":\"In order to improve our service and help you as quickly as possible, we informed the corresponding support engineer via mobile phone and the ticket has been automatically assigned. The support engineer will get back to you swiftly.\", "
					+ "\"assigned_to\":\"" + assignee + "\",\"status\": \"In-Progress\",\"assignment_group\":\""+assignmentGroup+"\"}}";


			LOG.info("payload data: " + postRequest);

			entity = new StringEntity(postRequest,ContentType.APPLICATION_JSON);
			httpPost.setEntity(entity);

			response = httpclient.execute(httpPost);

			statusCode = response.getStatusLine().getStatusCode();

			LOG.info(" Second response : "+response.getStatusLine().getStatusCode());

			BufferedReader rd = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));

			StringBuffer result = new StringBuffer();
			String line;
			while ((line = rd.readLine()) != null) {
				result.append(line);
			}

			LOG.info("response result: "+ result);

		}catch (UnknownHostException une) {

			LOG.error("Not able to connect to ServiceNow In ServiceNowIntegrator : " + une.getLocalizedMessage(), une);

			throw new UnknownHostException("Not able to connect to ServiceNow In ServiceNowIntegrator :" + une);
		} catch (Exception e) {

			LOG.error("Exception in assigning incidents with assignment group update in ServiceNow : " + e.getLocalizedMessage(), e);

			throw new Exception("Exception in assigning incidents with assignment group update in ServiceNow :" + e);
		} finally {
			assert httpclient != null;
			httpclient.close();
		}

		return statusCode;
	}

	public int changeAssignmentGroupAndAssignServiceRequest(String host, String userName, String password, String uri, String assignee, String taskNumber,String assignmentGroup)
			throws Exception{

		CloseableHttpClient httpclient = null;
		HttpPost httpPost;
		CloseableHttpResponse response;
		StringEntity entity;

		int statusCode;

		try{
			String encoding = java.util.Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
			httpclient = setAuthentication(host, userName, password);
			httpPost = new HttpPost(uri);
			httpPost.setHeader(AUTHORIZATION, "Basic " + encoding);
			httpPost.setHeader("Accept", "application/json");
			httpPost.setHeader("Content-type", "application/json");
			httpPost.setHeader("client_id", Utility.getConfig("client_id"));
			httpPost.setHeader("client_secret", Utility.getConfig("client_secret"));
			String postRequest;
			postRequest = "{\"header\":{\"transactionid\": \"1235\",	\"sourcesystemid\": \"ACCEN\",\"targetsystemid\": \"SNOW\" }, \"content\":"
					+ " { \"number\":\"" + taskNumber + "\", \"work_notes\":\"In order to improve our service and help you as quickly as possible, the ticket has been automatically assigned to the right support engineer. The engineer will get back to you swiftly.\", "
					+ "\"assigned_to\":\"" + assignee + "\",\"state\": \"2\",\"assignment_group\":\""+assignmentGroup+"\"}}";

			LOG.info("payload data: " + postRequest);

			entity = new StringEntity(postRequest,ContentType.APPLICATION_JSON);
			httpPost.setEntity(entity);

			response = httpclient.execute(httpPost);

			statusCode = response.getStatusLine().getStatusCode();

			LOG.info(" Second response : "+response.getStatusLine().getStatusCode());

			BufferedReader rd = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));

			StringBuilder result = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				result.append(line);
			}

			LOG.info("response result: "+ result);

		}catch (UnknownHostException une) {

			LOG.error("Not able to connect to ServiceNow In ServiceNowIntegrator : " + une.getLocalizedMessage(), une);

			throw new UnknownHostException("Not able to connect to ServiceNow In ServiceNowIntegrator :" + une);
		} catch (Exception e) {

			LOG.error("Exception in changeAssignmentGroupAndAssignServiceRequest in ServiceNow : " + e.getLocalizedMessage(), e);

			throw new Exception("Exception in changeAssignmentGroupAndAssignServiceRequest in ServiceNow :" + e);
		} finally {
			httpclient.close();
		}

		return statusCode;
	}
}
