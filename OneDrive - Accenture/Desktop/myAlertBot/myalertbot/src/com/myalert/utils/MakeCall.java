package com.myalert.utils;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;

import com.myalert.biz.CallAlertManagerBizImpl;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.type.PhoneNumber;

public class MakeCall {

	private static Map<String, String> localmap = new HashMap<>();

	private final static Logger logger = Logger.getLogger(CallAlertManagerBizImpl.class);
	public static Map<String, String> Makecall(Map<String, String> maps) throws URISyntaxException {
		try {
			if (maps.get("callstatus").equals("true")) {
				System.out.print("inside MAkeCall ");
				Twilio.init(maps.get("ACCOUNT_SID"), maps.get("AUTH_TOKEN"));
				String aa = null;
				try {
					aa = URLEncoder.encode(maps.get("callmsg"), "UTF-8");
				} catch (UnsupportedEncodingException e) {
					e.printStackTrace();
				}
				Call call = Call.creator(new PhoneNumber(maps.get("to_number")),
						new PhoneNumber(maps.get("from_number")), new URI(maps.get("callurl") + "?text=" + aa))
						.create();

				logger.info("Makecall===> " + call.getSid());
				localmap.put("sid", call.getSid());
				return localmap;
			}

		} catch (Exception e) {
			logger.error("Makecall exception " + e.getLocalizedMessage(),e);
		}
		return null;
	}

	public static Map<String, String> CheckCallStatus(Map<String, String> maps) throws URISyntaxException {
		try {
			if (maps.get("check").equals("true")) {
				Twilio.init(maps.get("ACCOUNT_SID"), maps.get("AUTH_TOKEN"));
				Call calls = Call.fetcher(maps.get("sid")).fetch();
				logger.info(calls.getTo());
				logger.info(calls.getStatus());
				logger.info(calls.getDuration());
				localmap.put("status", calls.getStatus().toString());
				localmap.put("duration", calls.getDuration());
				return localmap;
			}
		} catch (Exception e) {
			logger.error("CheckCallStatus exception " + e.getLocalizedMessage(),e);
		}
		return null;
	}
}
