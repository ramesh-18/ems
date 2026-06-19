package com.ems.features.login;

import com.ems.data.dto.Employee;
import com.ems.features.home.HomeView;
import com.ems.util.ConsoleInput;

import java.util.Scanner;

public class LoginView {
    private final LoginModel model;
    private final Scanner scanner;

    public LoginView() {
        this.model = new LoginModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        while (true) {
            System.out.println("\n--- EMS Login ---");
            System.out.print("Enter Email (or type 'exit' to quit): ");
            String email = scanner.nextLine().trim();
            
            if (email.equalsIgnoreCase("exit")) {
                System.out.println("Thank you for using EMS. Goodbye!");
                System.exit(0);
            }

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            model.authenticate(email, password);
        }
    }

    public void onLoginSuccessful(Employee employee) {
        System.out.println("Login Successful! Welcome, " + employee.getName());
        new HomeView(employee).init();
    }

    public void onLoginFailed(String message) {
        System.out.println("Login Failed: " + message);
    }
}
