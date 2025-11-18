
   
package com.example.taskmanager.service.impl;

import com.example.taskmanager.dto.CreateTaskRequest;
import com.example.taskmanager.dto.PagedResponse;
import com.example.taskmanager.dto.TaskDto;
import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.exception.NotFoundException;
import com.example.taskmanager.mapper.TaskMapper;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskServiceImpl implements TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskServiceImpl.class);
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    @Override
    public TaskDto createTask(UUID projectId, CreateTaskRequest request, String actor){
        Project p = projectRepository.findById(projectId).orElseThrow(()->new NotFoundException("Project not found"));
        Task t = Task.builder().project(p).title(request.getTitle()).description(request.getDescription())
                .status(request.getStatus()!=null?request.getStatus():TaskStatus.TODO)
                .assignee(request.getAssignee()).createdBy(actor).build();
        t = taskRepository.save(t);
        log.info("User {} created task {} in project {}", actor, t.getId(), projectId);
        return TaskMapper.toDto(t);
    }

    @Override
    @Transactional(readOnly=true)
    public PagedResponse<TaskDto> listTasks(UUID projectId, TaskStatus status, Pageable pageable){
        log.info("Listing tasks for project {} status {} page {} size {}", projectId, status, pageable.getPageNumber(), pageable.getPageSize());
        projectRepository.findById(projectId).orElseThrow(()->new NotFoundException("Project not found"));
        Page<Task> page = (status==null)? taskRepository.findByProjectId(projectId, pageable) :
                taskRepository.findByProjectIdAndStatus(projectId, status, pageable);
        return new PagedResponse<>(page.getContent().stream().map(TaskMapper::toDto).collect(Collectors.toList()),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional(readOnly=true)
    public TaskDto getTask(UUID projectId, UUID taskId){
        log.info("Fetching task {} under project {}", taskId, projectId);
        projectRepository.findById(projectId).orElseThrow(()->new NotFoundException("Project not found"));
        Task t = taskRepository.findById(taskId).orElseThrow(()->new NotFoundException("Task not found"));
        if(!t.getProject().getId().equals(projectId)) throw new NotFoundException("Task not found in project");
        return TaskMapper.toDto(t);
    }

    @Override
    public TaskDto updateTask(UUID projectId, UUID taskId, CreateTaskRequest request, String actor){
        Task t = taskRepository.findById(taskId).orElseThrow(()->new NotFoundException("Task not found"));
        if(!t.getProject().getId().equals(projectId)) throw new NotFoundException("Task not found in project");
        if(!isAdmin() && !actor.equals(t.getCreatedBy())){
            log.warn("Actor {} attempted update on task {} without ownership", actor, taskId);
            throw new NotFoundException("Not authorized to update task");
        }
        t.setTitle(request.getTitle());
        t.setDescription(request.getDescription());
        if(request.getStatus()!=null) t.setStatus(request.getStatus()); t.setAssignee(request.getAssignee());
        t = taskRepository.save(t);
        log.info("User {} updated task {}", actor, taskId);
        return TaskMapper.toDto(t);
    }

    @Override
    public void deleteTask(UUID projectId, UUID taskId, String actor){
        Task t = taskRepository.findById(taskId).orElseThrow(()->new NotFoundException("Task not found"));
        if(!t.getProject().getId().equals(projectId)) throw new NotFoundException("Task not found in project");
        if(!isAdmin() && !actor.equals(t.getCreatedBy())) {
            log.warn("Actor {} attempted delete on task {} without ownership", actor, taskId);
            throw new NotFoundException("Not authorized to delete task");
        }
        taskRepository.deleteById(taskId);
        log.info("User {} deleted task {}", actor, taskId);
    }
     private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
