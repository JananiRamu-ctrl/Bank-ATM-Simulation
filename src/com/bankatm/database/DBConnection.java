
package com.bankatm.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/bank_atm_db";

    public static Connection getConnection() throws SQLException {

        Properties properties = new Properties();

        try (FileInputStream input =
                new FileInputStream("db.properties")) {

            properties.load(input);

        } catch (IOException e) {
            throw new SQLException(
                "Unable to load database configuration.", e);
        }

        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password");

        if (user == null || password == null) {
            throw new SQLException(
                "Database username or password is missing.");
        }

        return DriverManager.getConnection(URL, user, password);
    }
}
