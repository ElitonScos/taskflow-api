package com.elitonscos.taskflow.dto;

import com.elitonscos.taskflow.task.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(@NotNull TaskStatus status, @NotNull Integer position) {}
