package com.example.taskmanager.service.impl;

import com.example.taskmanager.dto.CreateProjectRequest;
import com.example.taskmanager.dto.PagedResponse;
import com.example.taskmanager.dto.ProjectDto;
import com.example.taskmanager.entity.Project;
import com.example.taskmanager.exception.NotFoundException;
import com.example.taskmanager.mapper.ProjectMapper;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);
    private final ProjectRepository projectRepository;

    @Override
    public ProjectDto createProject(CreateProjectRequest request, String actor){
        log.info("User {} creating project {}", actor, request.getName());
        Project p = Project.builder().name(request.getName()).description(request.getDescription()).build();
        p = projectRepository.save(p);
        return ProjectMapper.toDto(p);
    }

    @Override
    @Transactional(readOnly=true)
    public PagedResponse<ProjectDto> listProjects(Pageable pageable){
        log.info("Listing projects page {} size {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Project> page = projectRepository.findAll(pageable);
        return new PagedResponse<>(page.getContent().stream().map(ProjectMapper::toDto).collect(Collectors.toList()),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional(readOnly=true)
    public ProjectDto getProject(UUID id){
        log.info("Fetching project {}", id);
        return projectRepository.findById(id).map(ProjectMapper::toDto)
                .orElseThrow(() -> new NotFoundException("Project not found"));
    }

    @Override
    public ProjectDto updateProject(UUID id, CreateProjectRequest request, String actor){
        Project p = projectRepository.findById(id).orElseThrow(()->new NotFoundException("Project not found"));
        p.setName(request.getName()); p.setDescription(request.getDescription());
        p = projectRepository.save(p);
        log.info("User {} updated project {}", actor, id);
        return ProjectMapper.toDto(p);
    }

    @Override
    public void deleteProject(UUID id, String actor){
        if(!projectRepository.existsById(id)) throw new NotFoundException("Project not found");
        projectRepository.deleteById(id);
        log.info("User {} deleted project {}", actor, id);
    }
}
