package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateProjectRequest;
import com.example.taskmanager.dto.PagedResponse;
import com.example.taskmanager.entity.Project;
import com.example.taskmanager.exception.NotFoundException;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.service.impl.ProjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ProjectServiceImplTest {
    @Mock private ProjectRepository projectRepository;
    private ProjectServiceImpl subject;
    @BeforeEach void setUp(){ MockitoAnnotations.openMocks(this); subject = new ProjectServiceImpl(projectRepository); }
    @Test void createProject_shouldSave(){
        CreateProjectRequest req = new CreateProjectRequest(); req.setName("Test Project"); req.setDescription("Desc");
        Project saved = Project.builder().id(UUID.randomUUID()).name(req.getName()).description(req.getDescription()).build();
        when(projectRepository.save(any())).thenReturn(saved);
        var dto = subject.createProject(req, "actor-1");
        verify(projectRepository,times(1)).save(any()); assertThat(dto.getName()).isEqualTo(req.getName());
    }

    @Test void getProject_notFound_shouldThrow(){
        UUID id = UUID.randomUUID();
        when(projectRepository.findById(id)).thenReturn(java.util.Optional.empty());
        assertThatThrownBy(() -> subject.getProject(id)).isInstanceOf(NotFoundException.class);
    }

    @Test void listProjects_shouldReturnPagedResponse(){
        Project p = Project.builder().id(UUID.randomUUID()).name("P1").description("d").build();
        when(projectRepository.findAll(PageRequest.of(0, 20))).thenReturn(new PageImpl<>(java.util.List.of(p)));
        PagedResponse<?> response = subject.listProjects(PageRequest.of(0,20));
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getTotalElements()).isEqualTo(1);
    }

    @Test void deleteProject_missing_shouldThrow(){
        UUID id = UUID.randomUUID();
        when(projectRepository.existsById(id)).thenReturn(false);
        assertThatThrownBy(() -> subject.deleteProject(id, "actor")).isInstanceOf(NotFoundException.class);
    }

    @Test void updateProject_shouldPersistChanges(){
        UUID id = UUID.randomUUID();
        Project existing = Project.builder().id(id).name("Old").description("Old desc").build();
        when(projectRepository.findById(id)).thenReturn(java.util.Optional.of(existing));
        when(projectRepository.save(existing)).thenReturn(existing);
        CreateProjectRequest req = new CreateProjectRequest(); req.setName("New"); req.setDescription("New desc");
        var dto = subject.updateProject(id, req, "actor");
        assertThat(dto.getName()).isEqualTo("New");
        verify(projectRepository).save(existing);
    }

    @Test void updateProject_missing_shouldThrow(){
        UUID id = UUID.randomUUID();
        when(projectRepository.findById(id)).thenReturn(java.util.Optional.empty());
        CreateProjectRequest req = new CreateProjectRequest(); req.setName("New"); req.setDescription("Desc");
        assertThatThrownBy(() -> subject.updateProject(id, req, "actor")).isInstanceOf(NotFoundException.class);
    }
}
