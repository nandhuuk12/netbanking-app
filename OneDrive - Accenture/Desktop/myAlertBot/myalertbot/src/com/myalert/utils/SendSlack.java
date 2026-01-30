package com.myalert.utils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myalert.model.SlackBean;

public class SendSlack {

	private static Map<String,String> localmap=new HashMap<>();

	public static Map<String,String> sendMessage(Map<String,Object> maps)
			throws ClientProtocolException, IOException {
		SlackBean bean = (SlackBean)maps.get("slack");
		CredentialsProvider credsProvider = new BasicCredentialsProvider();
		credsProvider.setCredentials(new AuthScope(new HttpHost(bean.getHost())),new UsernamePasswordCredentials(bean.getUsername(),bean.getPassword()));
		CloseableHttpClient httpclient = HttpClients.custom().setDefaultCredentialsProvider(credsProvider).build();

		HttpPost httpPost = new HttpPost(bean.getSlackUri());
		httpPost.setHeader("Accept", "application/json");
		httpPost.setHeader("Content-Type", "application/json");

		ObjectMapper mapper = new ObjectMapper();
		String jsonInString = mapper.writeValueAsString(bean);
		HttpEntity entity = new ByteArrayEntity(jsonInString.getBytes("utf-8"), ContentType.APPLICATION_JSON);

		httpPost.setEntity(entity);

		CloseableHttpResponse response = httpclient.execute(httpPost);
		String responseString = EntityUtils.toString(response.getEntity());

		System.out.println(responseString);
		localmap.put("sid", "test");
		return localmap;
	}

}
