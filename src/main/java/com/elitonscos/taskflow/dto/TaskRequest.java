package com.elitonscos.taskflow.dto;

import com.elitonscos.taskflow.task.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record TaskRequest(
        @NotBlank @Size(max = 160) String title,
        @Size(max = 2000) String description,
        TaskPriority priority,
        Long assigneeId,
        Instant dueDate) {}
