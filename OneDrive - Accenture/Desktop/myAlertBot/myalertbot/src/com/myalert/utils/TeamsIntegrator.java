package com.myalert.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

@ComponentScan
@Component
public class TeamsIntegrator {

    private final static Logger LOG = LoggerFactory.getLogger(TeamsIntegrator.class);

    public int sendMessageToChannel(String uri, String teamsMsg) throws Exception{

        int statusCode = 0;
        HttpURLConnection postConnection = null;

        try{

            URL url = new URL(uri);
            postConnection = (HttpURLConnection) url.openConnection();

            postConnection.setRequestMethod("POST");
            postConnection.setRequestProperty("Accept", "application/json");
            postConnection.setDoOutput(true);
            postConnection.setRequestProperty("Content-Type", "application/json");

            String input = "{\"text\": \"" + teamsMsg + "\"}";
            System.out.println("Input to teams channel "  + input);
            OutputStream outputStream = postConnection.getOutputStream();
            outputStream.write(input.getBytes());
            outputStream.flush();
            outputStream.close();
            statusCode = postConnection.getResponseCode();
            System.out.println(statusCode);
            System.out.println(postConnection.getResponseMessage());

            if(statusCode==HttpURLConnection.HTTP_OK) {
                BufferedReader br = new BufferedReader(new InputStreamReader((postConnection.getInputStream())));
                String output;
                while ((output = br.readLine()) != null) {
                    System.out.println(output);
                }
            }


        } catch (Exception e) {

            LOG.error("Exception in sendMessageToChannel: " + e);

            throw new Exception("Exception in sendMessageToChannel :" + e);
        } finally {
            assert postConnection != null;
            postConnection.disconnect();
        }

        return statusCode;
    }

}