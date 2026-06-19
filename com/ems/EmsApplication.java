package com.ems;

import com.ems.features.login.LoginView;
import com.ems.util.DatabaseConfig;

import java.sql.Connection;
import java.sql.SQLException;

public class EmsApplication {
    public static void start() {
        System.out.println("Welcome to Employee Management System (EMS)");
        
        // Check database connectivity
        try (Connection conn = DatabaseConfig.getConnection()) {
            System.out.println("Database connected successfully.");
        } catch (SQLException e) {
            System.err.println("Failed to connect to the database: " + e.getMessage());
            System.err.println("Please ensure MySQL is running and configured correctly in DatabaseConfig.java");
            System.exit(1);
        }

        new LoginView().init();
    }
}
