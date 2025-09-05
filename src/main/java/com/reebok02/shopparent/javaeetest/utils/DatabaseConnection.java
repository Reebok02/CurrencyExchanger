package com.reebok02.shopparent.javaeetest.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private final static String driver = "org.sqlite.JDBC";
    private final static String jdbcURL = "jdbc:sqlite:E:\\Idea Projects\\JavaEETest\\identifier.sqlite";
    private final static String jdbcUser = "postgres";
    private final static String jdbcPassword = "postgres";

    static {
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcURL, jdbcUser, jdbcPassword);
    }

}
