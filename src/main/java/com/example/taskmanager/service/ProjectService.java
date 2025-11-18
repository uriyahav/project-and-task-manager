package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateProjectRequest;
import com.example.taskmanager.dto.PagedResponse;
import com.example.taskmanager.dto.ProjectDto;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface ProjectService {
    ProjectDto createProject(CreateProjectRequest request, String actor);
    PagedResponse<ProjectDto> listProjects(Pageable pageable);
    ProjectDto getProject(UUID id);
    ProjectDto updateProject(UUID id, CreateProjectRequest request, String actor);
    void deleteProject(UUID id, String actor);
}
