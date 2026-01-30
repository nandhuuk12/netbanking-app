package com.myalert.utils;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DBUtil {

	private static String URL = "", USERNAME = "", PASSWD = "", CLASSFOR = "";
	private static final String DBURL ="DBurl", DBUSERNAME= "DBusername", DBPASSWD="DBpassword", CLSFORNAME="ClassforName";

	private static final Logger logger = LoggerFactory.getLogger(DBUtil.class);

	private Connection connection = null;
	private Statement statement = null;
	private CallableStatement callStatement = null;
	PreparedStatement pstmt = null;

	static {
		Map<String, String> map =Configurations.GetConfig();

		if(map.containsKey(DBURL)){

			URL = map.get(DBURL);
		}
		if(map.containsKey(DBUSERNAME)){

			USERNAME = map.get(DBUSERNAME);
		}
		if(map.containsKey(DBPASSWD)){

			PASSWD= map.get(DBPASSWD);
		}
		if(map.containsKey(CLSFORNAME)){

			CLASSFOR = map.get(CLSFORNAME);
		}
	}

	public CallableStatement getCallableStatement(String query){



		try{

			connection = getConnection();
			callStatement = connection.prepareCall(query);


		}catch(Exception e){

			logger.error("Exception in executing preparedStatement : "+ query + " : "+ e);
		}
		return callStatement;
	}


	public ResultSet executePreparedStatment(String query){

		ResultSet rs = null;

		try{

			connection = getConnection();
			pstmt = connection.prepareStatement(query);
			rs = pstmt.executeQuery();

		}catch(Exception e){

			logger.error("Exception in executing preparedStatement : "+ query + " : "+ e);
		}
		return rs;
	}

	public int executeUpdate(String query){

		int result = 0;

		try{
			connection = getConnection();
			statement = connection.createStatement();
			result = statement.executeUpdate(query);
		}catch(Exception e){
			logger.error("Exception in executing statement : "+ query + " : "+ e);
		}

		return result;
	}

	public Connection getConnection(){

		try{

			Class.forName(CLASSFOR).newInstance();
			connection = DriverManager.getConnection(URL, USERNAME, PASSWD);

		}catch(Exception e){

			logger.error("Exception in getting db connection : "+ e);
		}

		return connection;
	}

	public void closeConnection(ResultSet rss){

		try{

			if(rss!=null && !rss.isClosed()){

				rss.close();
			}
			if(statement !=null && !statement.isClosed()){

				statement.close();
			}
			if(pstmt !=null && !pstmt.isClosed()){

				pstmt.close();
			}
			if(callStatement !=null && !callStatement.isClosed()){

				callStatement.close();
			}
			if(connection !=null && !connection.isClosed() ){

				connection.close();
			}

		}catch(Exception e){

			logger.error("Error in closing the connection  : "+ e);
		}
	}

	public Statement getStatement(){

		try{

			connection = getConnection();
			statement = connection.createStatement();

		}catch(Exception e){

			logger.error("Exception in getStatement : "+ e);
		}

		return statement;
	}

	public void executeBatch(PreparedStatement preparedStatement,Connection connection) {
		try {
			connection.setAutoCommit(false);
			preparedStatement.executeBatch();
			connection.commit();
			connection.close();
		} catch (SQLException ex) {
			ex.printStackTrace();
			try {
				System.out.println("Transaction is being rolled back.");
				connection.rollback();
			} catch (Exception exe) {
				exe.printStackTrace();
			}
		}
	}
}
