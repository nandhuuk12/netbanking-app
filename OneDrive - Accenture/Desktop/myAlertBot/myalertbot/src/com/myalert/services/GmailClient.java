package com.myalert.services;

import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TimeZone;

import javax.mail.Flags;
import javax.mail.Folder;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Store;
import javax.mail.search.AndTerm;
import javax.mail.search.ComparisonTerm;
import javax.mail.search.ReceivedDateTerm;
import javax.mail.search.SearchTerm;

import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;

public class GmailClient {
    private final static Logger LOG = LoggerFactory.getLogger(GmailClient.class);

    public static List<String> GmailClientAPI() {

        Properties properties = System.getProperties();
        properties.setProperty("mail.store.protocol", "imaps");
        properties.setProperty("mail.imap.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        properties.setProperty("mail.imap.socketFactory.fallback", "false");
        Map<String, String> mapConfig;
        String dateTime;

        Session session = Session.getDefaultInstance(properties, null);
        Folder inbox;


        try {
            mapConfig = Configurations.GetConfig();
            String host = mapConfig.get("gmailHost");
            String user = mapConfig.get("gmailUser");
            String password = mapConfig.get("gmailPassword");
            String protocol = mapConfig.get("gmailProtocol");
            String timeZone = mapConfig.get("snowTimeZone");

            Store store = session.getStore(protocol);
            store.connect(host, user, password);
            inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);

            DateTime maxTime = new DateTime();
            maxTime = maxTime.plusDays(1);
            dateTime = getGmailLastQueryRuntime();

            if (dateTime == null) {
                dateTime = getCurrentTimeForGmailAccess(timeZone);
            }
            DateTimeFormatter formatter = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss");
            DateTime previousTime = DateTime.parse(dateTime,formatter);
            SearchTerm olderThan = new ReceivedDateTerm(ComparisonTerm.LE, maxTime.toDate());
            SearchTerm newerThan = new ReceivedDateTerm(ComparisonTerm.GE, previousTime.toDate());
            SearchTerm now = new AndTerm(newerThan, olderThan);

            Message[] messages = inbox.search(now);
            List<Message> messageList = Arrays.asList(messages);

            List<String> messageSubjectList = new ArrayList<>();
            messageList.forEach(message -> {
                try {
                    if (message.getSubject().startsWith("Alteryx:")){
                        message.setFlag(Flags.Flag.SEEN, true);
                        messageSubjectList.add(message.getSubject());
                    }

                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            });
            updateGmailLastQueryRuntime(getCurrentTimeForGmailAccess(timeZone));
            closeFolder(inbox);
            return messageSubjectList;
        } catch (MessagingException e) {
            throw new RuntimeException("Gmail Exception ::: " + e.getMessage());
        }
    }


    private static void closeFolder(Folder inbox) {
        try {
            if (inbox != null) {
				inbox.close(false);
			}
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    private static String getCurrentTimeForGmailAccess(String snowTimeZone) {

        long startTime = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startTime);
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        dateFormat.setTimeZone(TimeZone.getTimeZone(snowTimeZone));
        return dateFormat.format(cal.getTime());

    }

    public static String getGmailLastQueryRuntime() {

        DBUtil dbUtil = null;
        ResultSet rss;
        String lastUpdatedTime = null;
        try {

            dbUtil = new DBUtil();
            String qry = "select lastUpdatedOn from gmail_pull_timestamp";

            rss = dbUtil.executePreparedStatment(qry);

            while (rss.next()) {
                lastUpdatedTime = rss.getString(1);
            }


        }catch (Exception e) {
            LOG.error("Exception in UpdateLastQueryRuntime method of ServiceNow : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(null);
        }
        return lastUpdatedTime;

    }

    public static void updateGmailLastQueryRuntime(String lastUpdateTime) {

        DBUtil dbUtil = null;
        String qry;
        try {

            dbUtil = new DBUtil();

            qry = "update gmail_pull_timestamp set  lastUpdatedOn='" + lastUpdateTime + "'";

            dbUtil.executeUpdate(qry);

        } catch (Exception e) {
            LOG.error("Exception in updateGmailLastQueryRuntime method of Gmail : " + e);
        } finally {
            assert dbUtil != null;
            dbUtil.closeConnection(null);
        }
    }
}
