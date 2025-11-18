package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateTaskRequest;
import com.example.taskmanager.dto.PagedResponse;
import com.example.taskmanager.dto.TaskDto;
import com.example.taskmanager.entity.TaskStatus;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface TaskService {
    TaskDto createTask(UUID projectId, CreateTaskRequest request, String actor);
    PagedResponse<TaskDto> listTasks(UUID projectId, TaskStatus status, Pageable pageable);
    TaskDto getTask(UUID projectId, UUID taskId);
    TaskDto updateTask(UUID projectId, UUID taskId, CreateTaskRequest request, String actor);
    void deleteTask(UUID projectId, UUID taskId, String actor);
}
