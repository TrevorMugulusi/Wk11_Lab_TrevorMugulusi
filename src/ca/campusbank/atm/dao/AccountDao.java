
package ca.campusbank.atm.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.service.PinHasher;

public class AccountDao {

	public Account findByCredentials(String number, String pin) throws SQLException {

		String sql = "SELECT account_id, account_number, customer_name, balance "
				+ "FROM accounts WHERE account_number=? AND pin_hash=?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, number);
			stmt.setString(2, PinHasher.sha256(pin));

			try (ResultSet rs = stmt.executeQuery()) {

				if (rs.next()) {
					return new Account(rs.getInt("account_id"), rs.getString("account_number"),
							rs.getString("customer_name"), rs.getBigDecimal("balance"));
				}
			}
		}

		return null;
	}

	public Account findById(int id) throws SQLException {

		String sql = "SELECT account_id, account_number, customer_name, balance " + "FROM accounts WHERE account_id=?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, id);

			try (ResultSet rs = stmt.executeQuery()) {

				if (rs.next()) {
					return new Account(rs.getInt("account_id"), rs.getString("account_number"),
							rs.getString("customer_name"), rs.getBigDecimal("balance"));
				}
			}
		}

		return null;
	}
}
