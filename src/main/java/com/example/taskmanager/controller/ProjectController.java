package com.example.taskmanager.controller;

import com.example.taskmanager.dto.CreateProjectRequest;
import com.example.taskmanager.dto.PagedResponse;
import com.example.taskmanager.dto.ProjectDto;
import com.example.taskmanager.service.ProjectService;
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
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ProjectDto> create(@Valid @RequestBody CreateProjectRequest req,
                                             @AuthenticationPrincipal Jwt jwt){
        String actor = jwt.getClaimAsString("sub");
        return new ResponseEntity<>(projectService.createProject(req, actor), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<PagedResponse<ProjectDto>> list(@RequestParam(name = "page", defaultValue = "0") int page,
                                                         @RequestParam(name = "size", defaultValue = "20") int size){
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(projectService.listProjects(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ProjectDto> get(@PathVariable("id") UUID id){ return ResponseEntity.ok(projectService.getProject(id)); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectDto> update(@PathVariable("id") UUID id,
                                                                 @Valid @RequestBody CreateProjectRequest req,
                                                                 @AuthenticationPrincipal Jwt jwt){
        String actor = jwt.getClaimAsString("sub"); return ResponseEntity.ok(projectService.updateProject(id, req, actor));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt){
        String actor = jwt.getClaimAsString("sub"); projectService.deleteProject(id, actor); return ResponseEntity.noContent().build();
    }
}
