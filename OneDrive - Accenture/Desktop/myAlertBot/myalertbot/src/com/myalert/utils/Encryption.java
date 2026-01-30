package com.myalert.utils;

import java.io.Serializable;
import java.security.MessageDigest;

import javax.xml.bind.DatatypeConverter;

public class Encryption implements Serializable {

	private static final long serialVersionUID = -2879711160411012547L;

	public static String encryptPassword(String data) {

		String result = null;

		try {

			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			byte[] hash = digest.digest(data.getBytes("UTF-8"));

			return DatatypeConverter.printHexBinary(hash);

		} catch (Exception ex) {

			ex.printStackTrace();

		}
		return result;
	}
}
