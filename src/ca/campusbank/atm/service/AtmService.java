
package ca.campusbank.atm.service;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

import ca.campusbank.atm.dao.AccountDao;
import ca.campusbank.atm.dao.TransactionDao;
import ca.campusbank.atm.dao.DatabaseConnection;
import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;

public class AtmService {

	private AccountDao accounts = new AccountDao();
	private TransactionDao transactions = new TransactionDao();

	public Account login(String number, String pin) throws SQLException {
		return accounts.findByCredentials(number, pin);
	}

	public Account getAccount(int id) throws SQLException {
		Account account = accounts.findById(id);

		if (account == null) {
			throw new SQLException("Account not found.");
		}

		return account;
	}

	public List<BankTransaction> getRecentTransactions(int id) throws SQLException {
		return transactions.findRecentByAccountId(id);
	}

	public Account deposit(int id, BigDecimal amount) throws SQLException {
		validate(amount);
		return process(id, amount, "DEPOSIT");
	}

	public Account withdraw(int id, BigDecimal amount) throws SQLException {
		validate(amount);
		return process(id, amount, "WITHDRAWAL");
	}

	private Account process(int id, BigDecimal amount, String type) throws SQLException {

		String lockSql = "SELECT balance FROM accounts " + "WHERE account_id=? FOR UPDATE";

		String updateSql = "UPDATE accounts SET balance=? " + "WHERE account_id=?";

		String insertSql = "INSERT INTO transactions " + "(account_id, transaction_type, amount, balance_after) "
				+ "VALUES (?, ?, ?, ?)";

		try (Connection conn = DatabaseConnection.getConnection()) {

			conn.setAutoCommit(false);

			try {
				BigDecimal balance;

				try (PreparedStatement stmt = conn.prepareStatement(lockSql)) {

					stmt.setInt(1, id);

					try (ResultSet rs = stmt.executeQuery()) {
						if (!rs.next()) {
							throw new SQLException("Account not found.");
						}

						balance = rs.getBigDecimal("balance");
					}
				}

				BigDecimal newBalance;

				if (type.equals("DEPOSIT")) {
					newBalance = balance.add(amount);
				} else {
					if (balance.compareTo(amount) < 0) {
						throw new SQLException("Insufficient funds.");
					}

					newBalance = balance.subtract(amount);
				}

				if (newBalance.compareTo(new BigDecimal("9999999999.99")) > 0) {
					throw new SQLException("Balance limit exceeded.");
				}

				try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {

					stmt.setBigDecimal(1, newBalance);
					stmt.setInt(2, id);
					stmt.executeUpdate();
				}

				try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {

					stmt.setInt(1, id);
					stmt.setString(2, type);
					stmt.setBigDecimal(3, amount);
					stmt.setBigDecimal(4, newBalance);
					stmt.executeUpdate();
				}

				conn.commit();

			} catch (SQLException | RuntimeException e) {
				try {
					conn.rollback();
				} catch (SQLException rollbackError) {
					e.addSuppressed(rollbackError);
				}
				throw e;
			}
		}

		return getAccount(id);
	}

	private void validate(BigDecimal amount) {

		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Amount must be greater than zero.");
		}

		if (amount.scale() > 2) {
			throw new IllegalArgumentException("Use no more than two decimal places.");
		}

		if (amount.compareTo(new BigDecimal("9999999999.99")) > 0) {
			throw new IllegalArgumentException("Amount is too large.");
		}
	}
}
