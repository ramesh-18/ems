package com.ems.features.home;

import com.ems.data.dto.Employee;
import com.ems.data.enums.Role;
import com.ems.features.employee.EmployeeView;
import com.ems.features.task.TaskView;
import com.ems.util.ConsoleInput;

import java.util.Scanner;

public class HomeView {
    private final HomeModel model;
    private final Scanner scanner;

    public HomeView(Employee currentUser) {
        this.model = new HomeModel(this, currentUser);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        while (true) {
            System.out.println("\n--- EMS Home ---");
            
            if (model.getCurrentUser().getRole() == Role.ADMIN) {
                System.out.println("1. Manager Management (List/Add/Delete)");
                System.out.println("2. Logout");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine();
                switch (choice) {
                    case "1":
                        new EmployeeView(model.getCurrentUser()).initAccountManagement();
                        break;
                    case "2":
                        System.out.println("Logging out...");
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            } else if (model.getCurrentUser().getRole() == Role.MANAGER) {
                System.out.println("1. View My Tasks");
                System.out.println("2. Manage Tasks (Assign/Create)");
                System.out.println("3. Employee Management (Create Accounts)");
                System.out.println("4. Logout");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine();
                switch (choice) {
                    case "1":
                        new TaskView(model.getCurrentUser()).viewMyTasks();
                        break;
                    case "2":
                        new TaskView(model.getCurrentUser()).manageTasks();
                        break;
                    case "3":
                        new EmployeeView(model.getCurrentUser()).initAccountManagement();
                        break;
                    case "4":
                        System.out.println("Logging out...");
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            } else {
                System.out.println("1. View My Tasks");
                System.out.println("2. Logout");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine();
                switch (choice) {
                    case "1":
                        new TaskView(model.getCurrentUser()).viewMyTasks();
                        break;
                    case "2":
                        System.out.println("Logging out...");
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            }
        }
    }
}
