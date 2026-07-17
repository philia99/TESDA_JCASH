package com.jcash.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/jcash_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "";

    private static Connection connection = null;


    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] MySQL JDBC Driver not found. Add the JAR to your project.");
            System.exit(1);
        } catch (SQLException e) {
            System.out.println("[ERROR] Cannot connect to database: " + e.getMessage());
            System.exit(1);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to close connection: " + e.getMessage());
        }
    }
}