package com.ems.data.repository;

import com.ems.data.dto.Employee;
import com.ems.data.dto.Task;
import com.ems.data.dto.TaskAuditLog;
import com.ems.data.enums.Priority;
import com.ems.data.enums.Role;
import com.ems.data.enums.TaskStatus;
import com.ems.util.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmsDB {
    private static EmsDB instance;

    private EmsDB() {}

    public static EmsDB getInstance() {
        if (instance == null) {
            instance = new EmsDB();
        }
        return instance;
    }

    public void addEmployee(Employee employee) {
        String query = "INSERT INTO employees (name, email, password, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getEmail());
            pstmt.setString(3, employee.getPassword());
            pstmt.setString(4, employee.getRole().name());
            
            pstmt.executeUpdate();
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    employee.setId(generatedKeys.getLong(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Employee getEmployeeByEmail(String email) {
        String query = "SELECT * FROM employees WHERE email = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Employee(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        Role.valueOf(rs.getString("role"))
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String query = "SELECT * FROM employees";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                employees.add(new Employee(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password"),
                    Role.valueOf(rs.getString("role"))
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    public void addTask(Task task) {
        String query = "INSERT INTO tasks (title, description, assigned_by, assigned_to, priority, status, due_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setObject(3, task.getAssignedBy());
            pstmt.setObject(4, task.getAssignedTo());
            pstmt.setString(5, task.getPriority().name());
            pstmt.setString(6, task.getStatus().name());
            pstmt.setLong(7, task.getDueDate());
            
            pstmt.executeUpdate();
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    task.setId(generatedKeys.getLong(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Task> getTasksForEmployee(Long employeeId) {
        List<Task> result = new ArrayList<>();
        String query = "SELECT * FROM tasks WHERE assigned_to = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setLong(1, employeeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapResultSetToTask(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<Task> getAllTasks() {
        List<Task> result = new ArrayList<>();
        String query = "SELECT * FROM tasks";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                result.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public void updateTask(Task updatedTask) {
        String query = "UPDATE tasks SET title = ?, description = ?, assigned_by = ?, assigned_to = ?, priority = ?, status = ?, due_date = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, updatedTask.getTitle());
            pstmt.setString(2, updatedTask.getDescription());
            pstmt.setObject(3, updatedTask.getAssignedBy());
            pstmt.setObject(4, updatedTask.getAssignedTo());
            pstmt.setString(5, updatedTask.getPriority().name());
            pstmt.setString(6, updatedTask.getStatus().name());
            pstmt.setLong(7, updatedTask.getDueDate());
            pstmt.setLong(8, updatedTask.getId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean deleteEmployee(Long id) {
        String query = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void addAuditLog(TaskAuditLog log) {
        String query = "INSERT INTO task_audit_logs (task_id, old_status, new_status, changed_by, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setLong(1, log.getTaskId());
            pstmt.setString(2, log.getOldStatus() != null ? log.getOldStatus().name() : null);
            pstmt.setString(3, log.getNewStatus() != null ? log.getNewStatus().name() : null);
            pstmt.setString(4, log.getChangedBy());
            pstmt.setLong(5, log.getTimestamp());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<TaskAuditLog> getLogsForTask(Long taskId) {
        List<TaskAuditLog> result = new ArrayList<>();
        String query = "SELECT * FROM task_audit_logs WHERE task_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setLong(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.add(new TaskAuditLog(
                        rs.getLong("id"),
                        rs.getLong("task_id"),
                        rs.getString("old_status") != null ? TaskStatus.valueOf(rs.getString("old_status")) : null,
                        rs.getString("new_status") != null ? TaskStatus.valueOf(rs.getString("new_status")) : null,
                        rs.getString("changed_by"),
                        rs.getLong("timestamp")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    private Task mapResultSetToTask(ResultSet rs) throws SQLException {
        return new Task(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getObject("assigned_by", Long.class),
            rs.getObject("assigned_to", Long.class),
            Priority.valueOf(rs.getString("priority")),
            TaskStatus.valueOf(rs.getString("status")),
            rs.getLong("due_date")
        );
    }
}
