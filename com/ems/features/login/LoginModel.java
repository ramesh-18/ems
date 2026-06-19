package com.ems.features.login;

import com.ems.data.dto.Employee;
import com.ems.data.repository.EmsDB;

import java.util.regex.Pattern;

class LoginModel {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final LoginView view;

    LoginModel(LoginView view) {
        this.view = view;
    }

    void authenticate(String email, String password) {
        if (!isNotEmpty(email) || !isNotEmpty(password)) {
            view.onLoginFailed("Email and password cannot be empty.");
            return;
        }

        if (!isValidEmail(email)) {
            view.onLoginFailed("Invalid email format.");
            return;
        }

        if (!isValidPassword(password)) {
            view.onLoginFailed("Password must be at least 6 characters long.");
            return;
        }

        Employee employee = EmsDB.getInstance().getEmployeeByEmail(email);
        if (employee != null && employee.getPassword().equals(password)) {
            view.onLoginSuccessful(employee);
        } else {
            view.onLoginFailed("Invalid email or password.");
        }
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
