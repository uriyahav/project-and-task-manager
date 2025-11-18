package com.example.taskmanager.dto;

import com.example.taskmanager.entity.TaskStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class TaskDto {
    private UUID id;
    private UUID projectId;
    private String title;
    private String description;
    private TaskStatus status;
    private String createdBy;
    private String assignee;
    private Instant createdAt;
    private Instant updatedAt;
}
