package com.securefilevault.util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection{
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/ciphervault_db?sslMode=REQUIRED";
    private static final String USERNAME = "cipher_app";
    private DatabaseConnection(){
    }

    public static Connection getConnection() throws SQLException{
        String password = System.getenv("CIPHERVAULT_DB_PASSWORD");

        if(password == null || password.isBlank()){
            throw new SQLException("Database password is not configured");
        }
        return DriverManager.getConnection(URL, USERNAME, password);
    }   
}