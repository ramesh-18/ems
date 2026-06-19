package com.ems.data.dto;

import com.ems.data.enums.TaskStatus;

public class TaskAuditLog {
    private Long id;
    private Long taskId;
    private TaskStatus oldStatus;
    private TaskStatus newStatus;
    private String changedBy; // Email or Name
    private Long timestamp;

    public TaskAuditLog(Long id, Long taskId, TaskStatus oldStatus, TaskStatus newStatus, String changedBy, Long timestamp) {
        this.id = id;
        this.taskId = taskId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.timestamp = timestamp;
    }

    public Long getId() { return id; }
    public Long getTaskId() { return taskId; }
    public TaskStatus getOldStatus() { return oldStatus; }
    public TaskStatus getNewStatus() { return newStatus; }
    public String getChangedBy() { return changedBy; }
    public Long getTimestamp() { return timestamp; }
}
