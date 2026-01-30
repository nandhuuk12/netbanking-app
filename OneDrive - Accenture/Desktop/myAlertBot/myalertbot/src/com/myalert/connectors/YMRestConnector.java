package com.myalert.connectors;

import java.net.ConnectException;
import java.util.Arrays;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.Alert.config.AppConfig;
import com.Alert.config.AppProperties;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myalert.model.Incidents;
import com.myalert.model.YMRequest;
import com.myalert.model.YMResponse;

@Component
public class YMRestConnector {

    private final static org.apache.log4j.Logger logger = Logger.getLogger(YMRestConnector.class);
    private final static String TOKEN_HEADER = "x-auth-token";

    public void sendIncidentsToGchatFromYM(List<Incidents> incidentsList) throws ConnectException {

        ConfigurableApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class, AppProperties.class);
        AppProperties applicationProperties = context.getBean(AppProperties.class);
        AppConfig appConfig = context.getBean(AppConfig.class);
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set(TOKEN_HEADER,applicationProperties.getYmToken());

            YMRequest ymRequest = new YMRequest();
            ymRequest.setFunctionName("myAlertSendNotificationAPI");
            ymRequest.setArgs(incidentsList);

            HttpEntity<YMRequest> requestEntity = new HttpEntity<>(ymRequest, headers);
            System.out.println(requestEntity);
            RestTemplate restTemplate = appConfig.restTemplate();
            restTemplate.getMessageConverters().add(0, createMappingJacksonHttpMessageConverter());
            appConfig.restTemplate() .exchange(applicationProperties.getYmEndpoint(), HttpMethod.POST, requestEntity, YMResponse.class);

        }catch (Exception e){
            if (e.getMessage().contains("Connection refused")){
                throw new ConnectException(String.format("Connection was refused for endpoint", applicationProperties.getYmEndpoint()));
            }else {
                logger.error("Error in sending incident to Gchat via Yellow Messenger" + Arrays.toString(e.getStackTrace()));
            }
        }finally {
            context.close();
        }
    }

    private MappingJackson2HttpMessageConverter createMappingJacksonHttpMessageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(objectMapper);
        return converter;
    }
}
