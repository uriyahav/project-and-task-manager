package com.example.taskmanager.controller;

import com.example.taskmanager.dto.CreateTaskRequest;
import com.example.taskmanager.dto.PagedResponse;
import com.example.taskmanager.dto.TaskDto;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<TaskDto> create(@PathVariable("projectId") UUID projectId, @Valid @RequestBody CreateTaskRequest req,
                                          @AuthenticationPrincipal Jwt jwt){
        String actor = jwt.getClaimAsString("sub"); return new ResponseEntity<>(taskService.createTask(projectId, req, actor), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<PagedResponse<TaskDto>> list(@PathVariable("projectId") UUID projectId,
                                                       @RequestParam(name = "status", required = false) TaskStatus status,
                                                       @RequestParam(name = "page", defaultValue = "0") int page,
                                                       @RequestParam(name = "size", defaultValue = "20") int size){
        Pageable pageable = PageRequest.of(page, size); return ResponseEntity.ok(taskService.listTasks(projectId, status, pageable));
    }

    @GetMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<TaskDto> get(@PathVariable("projectId") UUID projectId, @PathVariable("taskId") UUID taskId){
        return ResponseEntity.ok(taskService.getTask(projectId, taskId));
    }

    @PutMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<TaskDto> update(@PathVariable("projectId") UUID projectId, @PathVariable("taskId") UUID taskId,
                                          @Valid @RequestBody CreateTaskRequest req, @AuthenticationPrincipal Jwt jwt){
        String actor = jwt.getClaimAsString("sub"); return ResponseEntity.ok(taskService.updateTask(projectId, taskId, req, actor));
    }

    @DeleteMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Void> delete(@PathVariable("projectId") UUID projectId, @PathVariable("taskId") UUID taskId,
                                       @AuthenticationPrincipal Jwt jwt){
        String actor = jwt.getClaimAsString("sub"); taskService.deleteTask(projectId, taskId, actor); return ResponseEntity.noContent().build();
    }
}
