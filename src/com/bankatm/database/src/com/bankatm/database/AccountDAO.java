
package com.bankatm.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.bankatm.model.Account;
import com.bankatm.model.Transaction;

public class AccountDAO {

    // Create account
    public boolean createAccount(Account account, String hashedPin) {

        String sql = "INSERT INTO accounts "
                + "(account_number, customer_name, pin_hash, balance) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, account.getAccountNumber());
            ps.setString(2, account.getCustomerName());
            ps.setString(3, hashedPin);
            ps.setBigDecimal(4, account.getBalance());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Account creation failed.");
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve PIN hash
    public String getPinHash(long accountNumber) {

        String sql = "SELECT pin_hash FROM accounts WHERE account_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("pin_hash");
                }
            }

        } catch (SQLException e) {
            System.out.println("Unable to retrieve PIN hash.");
            e.printStackTrace();
        }

        return null;
    }

    // Retrieve balance
    public BigDecimal getBalance(long accountNumber) {

        String sql = "SELECT balance FROM accounts WHERE account_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
            }

        } catch (SQLException e) {
            System.out.println("Unable to retrieve balance.");
            e.printStackTrace();
        }

        return null;
    }

    // Deposit money
    public boolean deposit(long accountNumber, BigDecimal amount) {

        String updateSql =
                "UPDATE accounts SET balance = balance + ? "
                + "WHERE account_number = ?";

        String transactionSql =
                "INSERT INTO transactions "
                + "(account_number, transaction_type, amount) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                    ps.setBigDecimal(1, amount);
                    ps.setLong(2, accountNumber);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                        con.prepareStatement(transactionSql)) {

                    ps.setLong(1, accountNumber);
                    ps.setString(2, "DEPOSIT");
                    ps.setBigDecimal(3, amount);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Deposit failed.");
            e.printStackTrace();
            return false;
        }
    }

    // Withdraw money
    public boolean withdraw(long accountNumber, BigDecimal amount) {

        String updateSql =
                "UPDATE accounts SET balance = balance - ? "
                + "WHERE account_number = ? AND balance >= ?";

        String transactionSql =
                "INSERT INTO transactions "
                + "(account_number, transaction_type, amount) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                    ps.setBigDecimal(1, amount);
                    ps.setLong(2, accountNumber);
                    ps.setBigDecimal(3, amount);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                        con.prepareStatement(transactionSql)) {

                    ps.setLong(1, accountNumber);
                    ps.setString(2, "WITHDRAWAL");
                    ps.setBigDecimal(3, amount);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Withdrawal failed.");
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve transaction history
    public List<Transaction> getTransactionHistory(long accountNumber) {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT transaction_id, transaction_type, "
                + "amount, transaction_date FROM transactions "
                + "WHERE account_number = ? "
                + "ORDER BY transaction_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Transaction transaction = new Transaction(
                            rs.getInt("transaction_id"),
                            rs.getString("transaction_type"),
                            rs.getBigDecimal("amount"),
                            rs.getTimestamp("transaction_date")
                    );

                    transactions.add(transaction);
                }
            }

        } catch (SQLException e) {
            System.out.println("Unable to retrieve transaction history.");
            e.printStackTrace();
        }

        return transactions;
    }
}
