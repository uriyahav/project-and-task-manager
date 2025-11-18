package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateTaskRequest;
import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.exception.NotFoundException;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class TaskServiceImplTest {
    @Mock private TaskRepository taskRepository;
    @Mock private ProjectRepository projectRepository;
    private TaskServiceImpl subject;
    @BeforeEach void setUp(){ MockitoAnnotations.openMocks(this); subject = new TaskServiceImpl(taskRepository, projectRepository); SecurityContextHolder.clearContext(); }
    @AfterEach void tearDown(){ SecurityContextHolder.clearContext(); }

    private void authenticate(String role){
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("auth-user", "N/A",
                        List.of(new SimpleGrantedAuthority(role))));
    }
    @Test void createTask_shouldSave(){
        UUID projectId = UUID.randomUUID(); Project p = Project.builder().id(projectId).name("P").build();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(p));
        CreateTaskRequest req = new CreateTaskRequest(); req.setTitle("T1"); req.setDescription("d"); req.setStatus(TaskStatus.TODO);
        Task saved = Task.builder().id(UUID.randomUUID()).title(req.getTitle()).description(req.getDescription()).project(p).createdBy("actor").status(req.getStatus()).build();
        when(taskRepository.save(any())).thenReturn(saved);
        var dto = subject.createTask(projectId, req, "actor"); verify(taskRepository,times(1)).save(any()); assertThat(dto.getTitle()).isEqualTo(req.getTitle());
    }
    @Test void listTasks_shouldReturnPage(){
        UUID projectId = UUID.randomUUID(); Project p = Project.builder().id(projectId).name("P").build();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(p));
        Task t = Task.builder().id(UUID.randomUUID()).title("T").project(p).build();
        when(taskRepository.findByProjectId(projectId, PageRequest.of(0,20))).thenReturn(new PageImpl<>(List.of(t)));
        var page = subject.listTasks(projectId, null, PageRequest.of(0,20)); assertThat(page.getContent()).hasSize(1);
    }

    @Test void listTasks_withStatusFilter_shouldUseStatusQuery(){
        UUID projectId = UUID.randomUUID(); Project p = Project.builder().id(projectId).name("P").build();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(p));
        Task t = Task.builder().id(UUID.randomUUID()).project(p).status(TaskStatus.TODO).build();
        when(taskRepository.findByProjectIdAndStatus(projectId, TaskStatus.TODO, PageRequest.of(0,20)))
                .thenReturn(new PageImpl<>(List.of(t)));
        var page = subject.listTasks(projectId, TaskStatus.TODO, PageRequest.of(0,20));
        assertThat(page.getContent()).hasSize(1);
        verify(taskRepository).findByProjectIdAndStatus(projectId, TaskStatus.TODO, PageRequest.of(0,20));
    }

    @Test void createTask_withoutStatus_shouldDefaultToTodo(){
        UUID projectId = UUID.randomUUID();
        Project p = Project.builder().id(projectId).name("P").build();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(p));
        Task saved = Task.builder().id(UUID.randomUUID()).project(p).status(TaskStatus.TODO).createdBy("actor").title("T").description("d").build();
        when(taskRepository.save(any())).thenReturn(saved);
        CreateTaskRequest req = new CreateTaskRequest(); req.setTitle("T"); req.setDescription("d");
        var dto = subject.createTask(projectId, req, "actor");
        assertThat(dto.getStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test void getTask_withMismatchedProject_shouldThrow(){
        UUID projectId = UUID.randomUUID();
        UUID otherProjectId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(Project.builder().id(projectId).build()));
        Task task = Task.builder().id(taskId).project(Project.builder().id(otherProjectId).build()).build();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        assertThatThrownBy(() -> subject.getTask(projectId, taskId)).isInstanceOf(NotFoundException.class);
    }

    @Test void updateTask_nonOwnerNonAdmin_shouldThrow(){
        UUID projectId = UUID.randomUUID(); UUID taskId = UUID.randomUUID();
        Task task = Task.builder().id(taskId).project(Project.builder().id(projectId).build()).createdBy("owner").status(TaskStatus.TODO).build();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        authenticate("ROLE_USER");
        CreateTaskRequest req = new CreateTaskRequest(); req.setTitle("T"); req.setDescription("d"); req.setStatus(TaskStatus.DONE);
        assertThatThrownBy(()->subject.updateTask(projectId, taskId, req, "other-user")).isInstanceOf(NotFoundException.class);
    }

    @Test void updateTask_adminBypassesOwnership(){
        UUID projectId = UUID.randomUUID(); UUID taskId = UUID.randomUUID();
        Task task = Task.builder().id(taskId).project(Project.builder().id(projectId).build()).createdBy("owner").status(TaskStatus.TODO).build();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        authenticate("ROLE_ADMIN");
        CreateTaskRequest req = new CreateTaskRequest(); req.setTitle("T"); req.setDescription("d"); req.setStatus(TaskStatus.IN_PROGRESS);
        var dto = subject.updateTask(projectId, taskId, req, "admin");
        assertThat(dto.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test void deleteTask_ownerAllowed(){
        UUID projectId = UUID.randomUUID(); UUID taskId = UUID.randomUUID();
        Task task = Task.builder().id(taskId).project(Project.builder().id(projectId).build()).createdBy("owner").build();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        authenticate("ROLE_USER");
        subject.deleteTask(projectId, taskId, "owner");
        verify(taskRepository).deleteById(taskId);
    }

    @Test void deleteTask_nonOwnerNonAdmin_shouldThrow(){
        UUID projectId = UUID.randomUUID(); UUID taskId = UUID.randomUUID();
        Task task = Task.builder().id(taskId).project(Project.builder().id(projectId).build()).createdBy("owner").build();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        authenticate("ROLE_USER");
        assertThatThrownBy(() -> subject.deleteTask(projectId, taskId, "other")).isInstanceOf(NotFoundException.class);
    }
}
