package com.myalert.utils;

import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;


public class SendEmail {

    public static void sendMail(List<String> recipientsId , String subject , String mailBody) {

        Map<String, String> mapConfig = Configurations.GetConfig();
        String host = mapConfig.get("gmailSmtpHost");
        String user = mapConfig.get("gmailUser");
        String password = mapConfig.get("gmailPassword");
        String port = mapConfig.get("gmailSmtpPort");
        String sslEnable = mapConfig.get("gmailSmtpSSLEnable");
        String auth = mapConfig.get("gmailSmtpAuth");
        String sfc = mapConfig.get("gmailSocketFactoryClass");
        String sff = mapConfig.get("gmailSocketFactoryFallback");

        Properties properties = System.getProperties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);
        properties.put("mail.smtp.ssl.enable", sslEnable);
        properties.put("mail.smtp.auth", auth);
        properties.put("mail.smtp.socketFactory.port", port);
        properties.put("mail.smtp.socketFactory.class", sfc);
        properties.put("mail.smtp.socketFactory.fallback", sff);

        Session session = Session.getInstance(properties, new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, password);
            }
        });
        session.setDebug(true);

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(user));
            String[] receiversArray = recipientsId.toArray(new String[0]);
            for (String recipient : receiversArray){
                message.addRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
            }
            message.setSubject(subject);
            message.setContent(mailBody,"text/html");

            System.out.println("Start transporting message...");
            Transport.send(message);
            System.out.println("Sent message successfully....");
        } catch (MessagingException mex) {
            mex.printStackTrace();
        }
    }
}

