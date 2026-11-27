package com.example.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Small helper class that opens a JDBC connection to the MySQL database "strutsdb".
 *
 * Every action that needs the database calls DatabaseConnection.getConnection()
 * inside a try-with-resources block, so the connection is closed automatically.
 */
public class DatabaseConnection {

    // JDBC URL: database "strutsdb" on the local MySQL server (default port 3306).
    // useSSL=false                 -> no SSL needed on a lab machine
    // allowPublicKeyRetrieval=true -> needed by MySQL 8 when SSL is off
    // serverTimezone=UTC           -> avoids time-zone errors from the driver
    private static final String URL =
            "jdbc:mysql://localhost:3306/strutsdb"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USER = "root";
    private static final String PASSWORD = "";       // TODO: put YOUR MySQL root password here (XAMPP default is empty)

    public static Connection getConnection() throws SQLException {
        try {
            // Load the MySQL Connector/J driver class (from mysql-connector-j-8.x.jar).
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found. Copy mysql-connector-j-8.4.0.jar into WEB-INF/lib.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
