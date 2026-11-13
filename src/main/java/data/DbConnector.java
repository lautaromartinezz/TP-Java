package data;

import util.AppLogger;

import java.sql.*;

public class DbConnector {

	private static DbConnector instancia;
	
	private String driver="com.mysql.cj.jdbc.Driver";
	private String host="localhost";
	private String port="3307";
	private String user="tpjava";
	private String password="tpjava";
	private String db="javaDB";
	private int conectados=0;
	private Connection conn=null;
	
	private DbConnector() {
		try {
			Class.forName(driver);
		} catch (ClassNotFoundException e) {
			AppLogger.error(DbConnector.class, "No se pudo cargar el driver JDBC: " + driver, e);
		}
	}
	
	public static DbConnector getInstancia() {
		if (instancia == null) {
			instancia = new DbConnector();
		}
		return instancia;
	}
	
	public Connection getConn() {
		try {
			if(conn==null || conn.isClosed()) {
				conn=DriverManager.getConnection("jdbc:mysql://"+host+":"+port+"/"+db, user, password);
			}
		} catch (SQLException e) {
			AppLogger.error(DbConnector.class, "No se pudo establecer la conexión a la base de datos", e);
		}
		conectados++;
		return conn;
	}
	
	public void releaseConn() {

	}

}