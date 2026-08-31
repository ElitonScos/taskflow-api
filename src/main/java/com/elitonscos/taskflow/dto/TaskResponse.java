package com.elitonscos.taskflow.dto;

import com.elitonscos.taskflow.task.Task;
import java.time.Instant;

public record TaskResponse(
        Long id,
        String title,
        String description,
        String status,
        String priority,
        Integer position,
        UserResponse assignee,
        UserResponse createdBy,
        Instant createdAt,
        Instant dueDate) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus().name(),
                task.getPriority().name(),
                task.getPosition(),
                task.getAssignee() != null ? UserResponse.from(task.getAssignee()) : null,
                UserResponse.from(task.getCreatedBy()),
                task.getCreatedAt(),
                task.getDueDate());
    }
}
