package com.ems.features.employee;

import com.ems.data.dto.Employee;
import com.ems.data.enums.Role;
import com.ems.data.repository.EmsDB;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

class EmployeeModel {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final EmployeeView view;

    EmployeeModel(EmployeeView view) {
        this.view = view;
    }

    List<Employee> getManagers() {
        List<Employee> allEmployees = EmsDB.getInstance().getAllEmployees();
        List<Employee> managers = new ArrayList<>();
        for (Employee e : allEmployees) {
            if (e.getRole() == Role.MANAGER) {
                managers.add(e);
            }
        }
        return managers;
    }

    void deleteAccount(Long id) {
        if (EmsDB.getInstance().deleteEmployee(id)) {
            view.onOperationSuccessful("Account deleted successfully.");
        } else {
            view.onOperationFailed("Failed to delete account. ID not found.");
        }
    }

    void createAccount(String name, String email, String password, Role role) {
        if (!isNotEmpty(name) || !isNotEmpty(email) || !isNotEmpty(password)) {
            view.onOperationFailed("All fields are required.");
            return;
        }

        if (!isValidEmail(email)) {
            view.onOperationFailed("Invalid email format.");
            return;
        }

        if (!isValidPassword(password)) {
            view.onOperationFailed("Password must be at least 6 characters long.");
            return;
        }

        if (EmsDB.getInstance().getEmployeeByEmail(email) != null) {
            view.onOperationFailed("An account with this email already exists.");
            return;
        }

        Employee newEmployee = new Employee(null, name, email, password, role);
        EmsDB.getInstance().addEmployee(newEmployee);
        view.onOperationSuccessful(role + " account created successfully for " + name);
    }

    private boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    private boolean isNotEmpty(String input) {
        return input != null && !input.trim().isEmpty();
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
}
