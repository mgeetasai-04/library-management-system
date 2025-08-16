package com.library;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBConnection {
    private static Connection conn = null;

    public static Connection getConnection() throws Exception {
        if (conn != null && !conn.isClosed()) return conn;

        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("config/db.properties")) {
            props.load(in);
        }
        String url = props.getProperty("jdbc.url");
        String user = props.getProperty("jdbc.username");
        String pass = props.getProperty("jdbc.password");

        Class.forName("com.mysql.cj.jdbc.Driver");
        conn = DriverManager.getConnection(url, user, pass);
        return conn;
    }
}
