
package ca.campusbank.atm.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

	public static Connection getConnection() throws SQLException {

		String url = "jdbc:mysql://localhost:3306/campus_atm_db";
		String user = "root";
		String password = System.getenv("ATM_DB_PASSWORD");

		return DriverManager.getConnection(url, user, password);
	}
}
