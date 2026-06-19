package com.ems.features.task;

import com.ems.data.dto.Employee;
import com.ems.data.dto.Task;
import com.ems.data.dto.TaskAuditLog;
import com.ems.data.enums.Priority;
import com.ems.data.enums.Role;
import com.ems.data.enums.TaskStatus;
import com.ems.data.repository.EmsDB;

import java.util.ArrayList;
import java.util.List;

class TaskModel {
    private final TaskView view;

    public TaskModel(TaskView view) {
        this.view = view;
    }

    public List<Task> getMyTasks(Long employeeId) {
        return EmsDB.getInstance().getTasksForEmployee(employeeId);
    }

    public List<Task> getAllTasks() {
        return EmsDB.getInstance().getAllTasks();
    }

    public List<Task> getTasksAssignedBy(Long managerId) {
        List<Task> allTasks = EmsDB.getInstance().getAllTasks();
        List<Task> result = new ArrayList<>();
        for (Task t : allTasks) {
            if (t.getAssignedBy() != null && t.getAssignedBy().equals(managerId)) {
                result.add(t);
            }
        }
        return result;
    }

    public List<Employee> getEligibleEmployees(Long currentUserId) {
        List<Employee> allEmployees = EmsDB.getInstance().getAllEmployees();
        List<Employee> eligible = new ArrayList<>();
        for (Employee e : allEmployees) {
            if ((e.getRole() == Role.MANAGER || e.getRole() == Role.EMPLOYEE) && !e.getId().equals(currentUserId)) {
                eligible.add(e);
            }
        }
        return eligible;
    }

    public void createTask(String title, String description, Long assignedBy, Long assignedTo, Priority priority, Long dueDate) {
        if (dueDate != null) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            long startOfToday = cal.getTimeInMillis();

            if (dueDate < startOfToday) {
                view.onTaskOperationFailed("Due date must be today or a future date.");
                return;
            }
        }
        Task task = new Task(null, title, description, assignedBy, assignedTo, priority, TaskStatus.OPEN, dueDate);
        EmsDB.getInstance().addTask(task);
        view.onTaskOperationSuccessful("Task created and assigned successfully!");
    }

    public void updateTaskStatus(Task task, TaskStatus newStatus, String changedBy) {
        TaskStatus oldStatus = task.getStatus();
        task.setStatus(newStatus);
        EmsDB.getInstance().updateTask(task);

        TaskAuditLog log = new TaskAuditLog(null, task.getId(), oldStatus, newStatus, changedBy, System.currentTimeMillis());
        EmsDB.getInstance().addAuditLog(log);

        view.onTaskOperationSuccessful("Task status updated!");
    }

    public List<TaskAuditLog> getTaskHistory(Long taskId) {
        return EmsDB.getInstance().getLogsForTask(taskId);
    }
}
