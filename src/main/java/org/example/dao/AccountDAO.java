package org.example.dao;

import org.example.model.Account;
import org.example.util.DBUtil;
import org.example.util.LoggerUtil;

import java.sql.*;

public class AccountDAO {

    public Account login(String name, String password) {
        String sql = "SELECT * FROM accounts WHERE name = ? AND password = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                System.out.println("Login successful!");
                return new Account(name, balance, password);
            } else {
                System.out.println("Invalid name or password.");
            }

        } catch (SQLException e) {
            System.out.println("Error connecting: " + e.getMessage());
        }
        return null;
    }

    public void deposit(Account account, double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }

        String sql = "UPDATE accounts SET balance = balance + ? WHERE name = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, amount);
            ps.setString(2, account.getName());
            int rows = ps.executeUpdate();

            if (rows > 0) {
                String balanceSql = "SELECT balance FROM accounts WHERE name = ?";
                try (PreparedStatement ps2 = conn.prepareStatement(balanceSql)) {
                    ps2.setString(1, account.getName());
                    ResultSet rs = ps2.executeQuery();
                    if (rs.next()) {
                        double newBalance = rs.getDouble("balance");
                        account.setBalance(newBalance);
                        System.out.println("Deposit successful! New balance: " + newBalance);
                        LoggerUtil.log(account.getName() + " deposited " + amount + " (new balance: " + newBalance + ")");
                    }
                }
            } else {
                System.out.println("Account not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error depositing amount: " + e.getMessage());
        }
    }

    public void withdraw(Account account, double amount) {
        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE name = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSql)) {

            conn.setAutoCommit(false);
            double balance = account.getBalance();

            if (balance >= amount) {
                ps.setDouble(1, amount);
                ps.setString(2, account.getName());
                int rows = ps.executeUpdate();

                if (rows > 0) {
                    conn.commit();
                    String balanceSql = "SELECT balance FROM accounts WHERE name = ?";
                    try (PreparedStatement ps2 = conn.prepareStatement(balanceSql)) {
                        ps2.setString(1, account.getName());
                        ResultSet rs = ps2.executeQuery();
                        if (rs.next()) {
                            double newBalance = rs.getDouble("balance");
                            account.setBalance(newBalance);
                            System.out.println("Withdrawal successful! New balance: " + newBalance);
                            LoggerUtil.log(account.getName() + " withdrew " + amount + " (new balance: " + newBalance + ")");
                        }
                    }
                }
            } else {
                conn.rollback();
                System.out.println("Insufficient funds — transaction cancelled.");
                LoggerUtil.log(account.getName() + " attempted to withdraw " + amount + " but had insufficient funds.");
            }

        } catch (SQLException e) {
            System.out.println("Withdrawal unsuccessful: " + e.getMessage());
        }
    }

    public void transfer(Account fromAccount, String toAccountName, double amount) {
        String withdrawSql = "UPDATE accounts SET balance = balance - ? WHERE name = ?";
        String depositSql = "UPDATE accounts SET balance = balance + ? WHERE name = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement withdrawPs = conn.prepareStatement(withdrawSql);
             PreparedStatement depositPs = conn.prepareStatement(depositSql)) {

            conn.setAutoCommit(false);
            double balance = fromAccount.getBalance();

            if (balance >= amount) {
                withdrawPs.setDouble(1, amount);
                withdrawPs.setString(2, fromAccount.getName());
                depositPs.setDouble(1, amount);
                depositPs.setString(2, toAccountName);

                int rows1 = withdrawPs.executeUpdate();
                int rows2 = depositPs.executeUpdate();

                if (rows1 > 0 && rows2 > 0) {
                    conn.commit();

                    // update local balance + show message
                    String balanceSql = "SELECT balance FROM accounts WHERE name = ?";
                    try (PreparedStatement ps2 = conn.prepareStatement(balanceSql)) {
                        ps2.setString(1, fromAccount.getName());
                        ResultSet rs = ps2.executeQuery();
                        if (rs.next()) {
                            double newBalance = rs.getDouble("balance");
                            fromAccount.setBalance(newBalance);
                            System.out.println("Transfer successful! You sent " + amount + " to " + toAccountName);
                            System.out.println("Your new balance: " + newBalance);
                            LoggerUtil.log(fromAccount.getName() + " transferred " + amount + " to " + toAccountName + " (new balance: " + newBalance + ")");
                        }
                    }
                } else {
                    conn.rollback();
                    System.out.println("Transfer failed — check account names.");
                }

            } else {
                conn.rollback();
                System.out.println("Insufficient funds — transfer cancelled.");
                LoggerUtil.log(fromAccount.getName() + " attempted transfer of " + amount + " to " + toAccountName + " but had insufficient funds.");
            }

        } catch (SQLException e) {
            System.out.println("Transfer unsuccessful: " + e.getMessage());
        }
    }
}
