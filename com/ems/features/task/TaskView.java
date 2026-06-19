package com.ems.features.task;

import com.ems.data.dto.Employee;
import com.ems.data.dto.Task;
import com.ems.data.dto.TaskAuditLog;
import com.ems.data.enums.Priority;
import com.ems.data.enums.Role;
import com.ems.data.enums.TaskStatus;
import com.ems.util.ConsoleInput;
import com.ems.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class TaskView {
    private final TaskModel model;
    private final Scanner scanner;
    private final Employee currentUser;

    public TaskView(Employee currentUser) {
        this.model = new TaskModel(this);
        this.scanner = ConsoleInput.getScanner();
        this.currentUser = currentUser;
    }

    public void viewMyTasks() {
        List<Task> tasks = model.getMyTasks(currentUser.getId());
        if (tasks.isEmpty()) {
            System.out.println("No tasks assigned to you.");
            return;
        }

        System.out.println("\n--- My Tasks ---");
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            System.out.println((i + 1) + ". " + t.getTitle() + 
                " | Status: " + t.getStatus() + 
                " | Priority: " + t.getPriority() + 
                " | Due: " + ParseHelper.formatDate(t.getDueDate()));
        }

        System.out.print("\nEnter task number to update status (or 0 to go back): ");
        String input = scanner.nextLine();
        try {
            int choice = Integer.parseInt(input);
            if (choice > 0 && choice <= tasks.size()) {
                updateTaskStatus(tasks.get(choice - 1));
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private void updateTaskStatus(Task task) {
        System.out.println("1. OPEN");
        System.out.println("2. IN_PROGRESS");
        System.out.println("3. COMPLETED");
        System.out.print("Select new status: ");
        String choice = scanner.nextLine();
        switch (choice) {
            case "1": model.updateTaskStatus(task, TaskStatus.OPEN, currentUser.getName()); break;
            case "2": model.updateTaskStatus(task, TaskStatus.IN_PROGRESS, currentUser.getName()); break;
            case "3": model.updateTaskStatus(task, TaskStatus.COMPLETED, currentUser.getName()); break;
            default: System.out.println("Invalid choice.");
        }
    }

    public void manageTasks() {
        System.out.println("\n--- Task Management ---");
        System.out.println("1. Create New Task");
        System.out.println("2. View All Tasks & History");
        System.out.println("3. Go Back");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1":
                promptCreateTask();
                break;
            case "2":
                viewAllTasksAndHistory();
                break;
            case "3":
                return;
            default:
                System.out.println("Invalid option.");
        }
    }

    private void viewAllTasksAndHistory() {
        List<Task> tasks;
        if (currentUser.getRole() == Role.ADMIN) {
            tasks = model.getAllTasks();
        } else {
            tasks = model.getTasksAssignedBy(currentUser.getId());
        }

        if (tasks.isEmpty()) {
            System.out.println("No tasks found for your management scope.");
            return;
        }

        System.out.println("\n--- Tasks Under Your Supervision ---");
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            System.out.println((i + 1) + ". " + t.getTitle() + " | Status: " + t.getStatus());
        }

        System.out.print("\nEnter task number to view its audit history (or 0 to go back): ");
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            if (choice > 0 && choice <= tasks.size()) {
                showTaskAuditLog(tasks.get(choice - 1));
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private void showTaskAuditLog(Task task) {
        List<TaskAuditLog> logs = model.getTaskHistory(task.getId());
        System.out.println("\n--- Audit Log for: " + task.getTitle() + " ---");
        if (logs.isEmpty()) {
            System.out.println("No status changes recorded yet.");
            return;
        }

        for (TaskAuditLog log : logs) {
            System.out.println("[" + ParseHelper.formatDateTime(log.getTimestamp()) + "] " +
                log.getChangedBy() + " changed status from " + 
                log.getOldStatus() + " to " + log.getNewStatus());
        }
    }

    private void promptCreateTask() {
        System.out.println("\n--- Create & Assign Task ---");
        System.out.print("Enter Task Title: ");
        String title = scanner.nextLine();
        System.out.print("Enter Task Description: ");
        String description = scanner.nextLine();

        System.out.println("\nSelect Assignee (Manager or Employee):");
        List<Employee> employees = model.getEligibleEmployees(currentUser.getId());
        if (employees.isEmpty()) {
            System.out.println("No eligible users found to assign tasks to.");
            return;
        }

        for (int i = 0; i < employees.size(); i++) {
            Employee e = employees.get(i);
            System.out.println((i + 1) + ". " + e.getName() + " (" + e.getEmail() + ")");
        }
        System.out.print("Select Employee Index: ");
        int empIndex;
        try {
            empIndex = Integer.parseInt(scanner.nextLine()) - 1;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Task creation cancelled.");
            return;
        }

        Long assignedTo = (empIndex >= 0 && empIndex < employees.size()) ? employees.get(empIndex).getId() : null;
        if (assignedTo == null) {
            System.out.println("Invalid employee selection. Task creation cancelled.");
            return;
        }

        System.out.println("Priority: 1. P1, 2. P2, 3. P3");
        System.out.print("Select Priority: ");
        int pChoice;
        try {
            pChoice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            pChoice = 2; // Default
        }
        Priority priority = Priority.P2;
        if (pChoice == 1) priority = Priority.P1;
        else if (pChoice == 3) priority = Priority.P3;

        System.out.print("Enter Due Date (dd-mm-yyyy) or press Enter to skip: ");
        String dateInput = scanner.nextLine();
        Long dueDate = ParseHelper.parseDate(dateInput);
        if (!dateInput.isEmpty() && dueDate == null) {
            System.out.println("Invalid date format. Proceeding without a due date.");
        }

        model.createTask(title, description, currentUser.getId(), assignedTo, priority, dueDate);
    }

    public void onTaskOperationSuccessful(String message) {
        System.out.println(message);
    }

    public void onTaskOperationFailed(String message) {
        System.out.println("Error: " + message);
    }
}
