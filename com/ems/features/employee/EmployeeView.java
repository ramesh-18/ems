package com.ems.features.employee;

import com.ems.data.dto.Employee;
import com.ems.data.enums.Role;
import com.ems.util.ConsoleInput;

import java.util.List;
import java.util.Scanner;

public class EmployeeView {
    private final EmployeeModel model;
    private final Scanner scanner;
    private final Employee currentUser;

    public EmployeeView(Employee currentUser) {
        this.model = new EmployeeModel(this);
        this.scanner = ConsoleInput.getScanner();
        this.currentUser = currentUser;
    }

    public void initAccountManagement() {
        if (currentUser.getRole() == Role.ADMIN) {
            manageManagers();
        } else if (currentUser.getRole() == Role.MANAGER) {
            initAccountCreation(); // Managers only add employees
        }
    }

    private void manageManagers() {
        while (true) {
            System.out.println("\n--- Manager Management ---");
            System.out.println("1. List Managers");
            System.out.println("2. Add Manager");
            System.out.println("3. Delete Manager");
            System.out.println("4. Go Back");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    listManagers();
                    break;
                case "2":
                    initAccountCreation();
                    break;
                case "3":
                    deleteManagerPrompt();
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void listManagers() {
        List<Employee> managers = model.getManagers();
        if (managers.isEmpty()) {
            System.out.println("No managers found.");
            return;
        }
        System.out.println("\n--- Manager List ---");
        for (Employee m : managers) {
            System.out.println("ID: " + m.getId() + " | Name: " + m.getName() + " | Email: " + m.getEmail());
        }
    }

    private void deleteManagerPrompt() {
        listManagers();
        System.out.print("Enter Manager ID to delete (or 0 to cancel): ");
        try {
            long id = Long.parseLong(scanner.nextLine());
            if (id != 0) {
                model.deleteAccount(id);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    public void initAccountCreation() {
        System.out.println("\n--- Create Account ---");
        
        Role roleToCreate;
        if (currentUser.getRole() == Role.ADMIN) {
            System.out.println("Role: MANAGER");
            roleToCreate = Role.MANAGER;
        } else if (currentUser.getRole() == Role.MANAGER) {
            System.out.println("Role: EMPLOYEE");
            roleToCreate = Role.EMPLOYEE;
        } else {
            System.out.println("You do not have permission to create accounts.");
            return;
        }

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        model.createAccount(name, email, password, roleToCreate);
    }

    public void onOperationSuccessful(String message) {
        System.out.println(message);
    }

    public void onOperationFailed(String message) {
        System.out.println("Error: " + message);
    }
}
