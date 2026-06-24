package com.firstbank.db;

import com.firstbank.model.Account;

import java.io.File;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles all persistence to the MS Access database (accounts.accdb) using
 * the UCanAccess JDBC driver. UCanAccess lets a pure-Java app read/write
 * .accdb files WITHOUT needing MS Access installed or any ODBC driver,
 * which makes it work on Windows, macOS, and Linux alike.
 *
 * Setup needed (see README.md):
 *   1. Download the UCanAccess jar bundle (UCanAccess + Jackcess + commons-lang + commons-logging + hsqldb)
 *   2. Add all jars to the project's classpath / lib folder
 *   3. accounts.accdb is created automatically on first run if it does not exist
 */
public class DatabaseHelper {

    private static final String DB_FILE = "accounts.accdb";
    private static final String DB_URL = "jdbc:ucanaccess://" + DB_FILE + ";newdatabaseversion=V2010";

    private Connection connection;

    /** Per-year, per-branch sequential counters kept in memory and backed by the DB. */
    private final Map<String, Integer> sequenceCache = new HashMap<>();

    public DatabaseHelper() throws SQLException {
        boolean isNew = !new File(DB_FILE).exists();
        connection = DriverManager.getConnection(DB_URL);
        if (isNew) {
            createSchema();
        }
    }

    private void createSchema() throws SQLException {
        String sql = "CREATE TABLE Accounts (" +
                "AccountNumber VARCHAR(20) PRIMARY KEY, " +
                "FirstName VARCHAR(30), " +
                "LastName VARCHAR(30), " +
                "Nin VARCHAR(14), " +
                "Email VARCHAR(100), " +
                "PhoneNumber VARCHAR(15), " +
                "AccountType VARCHAR(20), " +
                "Branch VARCHAR(20), " +
                "DateOfBirth VARCHAR(10), " +
                "OpeningDeposit DOUBLE, " +
                "CreatedAt VARCHAR(25)" +
                ")";
        try (Statement st = connection.createStatement()) {
            st.execute(sql);
        }
    }

    /**
     * Generates the next account number in the format BRANCHCODE-YYYY-xxxxxx
     * using a per-year, per-branch sequential counter, e.g. KLA-2026-000142.
     * The counter is derived by counting existing rows for that branch+year
     * in the database, so it survives application restarts.
     */
    public synchronized String generateAccountNumber(String branch, int year) throws SQLException {
        String branchCode = branchCode(branch);
        String prefix = branchCode + "-" + year + "-";

        String sql = "SELECT COUNT(*) FROM Accounts WHERE AccountNumber LIKE ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;
                if (rs.next()) {
                    count = rs.getInt(1);
                }
                int next = count + 1;
                return prefix + String.format("%06d", next);
            }
        }
    }

    private String branchCode(String branch) {
        switch (branch) {
            case "Kampala": return "KLA";
            case "Gulu": return "GUL";
            case "Mbarara": return "MBR";
            case "Jinja": return "JJA";
            case "Mbale": return "MBL";
            default: return "GEN";
        }
    }

    /** Inserts the new account record into the Accounts table. */
    public void saveAccount(Account account) throws SQLException {
        String sql = "INSERT INTO Accounts (AccountNumber, FirstName, LastName, Nin, Email, " +
                "PhoneNumber, AccountType, Branch, DateOfBirth, OpeningDeposit, CreatedAt) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, account.getAccountNumber());
            ps.setString(2, account.getFirstName());
            ps.setString(3, account.getLastName());
            ps.setString(4, account.getNin());
            ps.setString(5, account.getEmail());
            ps.setString(6, account.getPhoneNumber());
            ps.setString(7, account.accountTypeName());
            ps.setString(8, account.getBranch());
            ps.setString(9, account.getDateOfBirth().toString());
            ps.setDouble(10, account.getOpeningDeposit());
            ps.setString(11, java.time.LocalDateTime.now().toString());
            ps.executeUpdate();
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
