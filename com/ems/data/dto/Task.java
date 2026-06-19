package com.ems.data.dto;

import com.ems.data.enums.Priority;
import com.ems.data.enums.TaskStatus;

public class Task {
    private Long id;
    private String title;
    private String description;
    private Long assignedBy; // Manager ID
    private Long assignedTo; // Employee ID
    private Priority priority;
    private TaskStatus status;
    private Long dueDate;

    public Task(Long id, String title, String description, Long assignedBy, Long assignedTo, Priority priority, TaskStatus status, Long dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.assignedBy = assignedBy;
        this.assignedTo = assignedTo;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getAssignedBy() { return assignedBy; }
    public void setAssignedBy(Long assignedBy) { this.assignedBy = assignedBy; }

    public Long getAssignedTo() { return assignedTo; }
    public void setAssignedTo(Long assignedTo) { this.assignedTo = assignedTo; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

    public Long getDueDate() { return dueDate; }
    public void setDueDate(Long dueDate) { this.dueDate = dueDate; }
}
