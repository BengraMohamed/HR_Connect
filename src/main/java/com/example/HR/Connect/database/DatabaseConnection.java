package com.example.HR.Connect.database;

import com.example.HR.Connect.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static Connection connection;

    private DatabaseConnection() {
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = connect();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not check the connection state", e);
        }
        return connection;
    }

    private static Connection connect() {
        Properties prop = new Properties();


        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/com/example/HR/Connect/config/db.properties")) {
            if (in == null) {
                throw new DataAccessException("com/example/HR/Connect/config/db.properties not found");
            }
            prop.load(in);

            Connection conn = DriverManager.getConnection(
                    prop.getProperty("db.url"),
                    prop.getProperty("db.user"),
                    prop.getProperty("db.password"));
            System.out.println("Database connection established");
            return conn;

        } catch (IOException | SQLException e) {
            throw new DataAccessException("Could not connect to the database", e);
        }
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed");
            } catch (SQLException e) {
                throw new DataAccessException("Could not close the connection", e);
            } finally {
                connection = null;
            }
        }
    }
}