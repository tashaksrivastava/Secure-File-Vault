package com.securefilevault;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.securefilevault.util.DatabaseConnection;

public class DatabaseConnectionTest {

    public static void main(String[] args) {

        String sql = "SELECT COUNT(*) FROM users";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            System.out.println("Database connected successfully!");

            System.out.println("Database Name: "
                    + con.getCatalog());

            System.out.println("Database User: "
                    + con.getMetaData().getUserName());

            if (rs.next()) {
                System.out.println("Total Users: "
                        + rs.getInt(1));
            }

        } catch (SQLException e) {

            System.out.println("Database operation failed!");
            System.out.println(e.getMessage());

        }
    }
}