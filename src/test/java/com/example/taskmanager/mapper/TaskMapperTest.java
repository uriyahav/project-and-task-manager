package com.example.taskmanager.mapper;

import com.example.taskmanager.dto.TaskDto;
import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TaskMapperTest {

    @Test
    void toDto_shouldReturnNullWhenEntityIsNull() {
        assertThat(TaskMapper.toDto(null)).isNull();
    }

    @Test
    void toDto_shouldMapAllFieldsCorrectly() {
        // given
        UUID projectId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();
        Instant now = Instant.now();

        Project project = new Project();
        project.setId(projectId);

        Task task = new Task();
        task.setId(taskId);
        task.setProject(project);
        task.setTitle("Task 1");
        task.setDescription("Description");
        task.setStatus(TaskStatus.TODO);
        task.setCreatedBy("john");
        task.setAssignee("alice");
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        TaskDto expected = TaskDto.builder()
                .id(taskId)
                .projectId(projectId)
                .title("Task 1")
                .description("Description")
                .status(TaskStatus.TODO)
                .createdBy("john")
                .assignee("alice")
                .createdAt(now)
                .updatedAt(now)
                .build();

        // when
        TaskDto actual = TaskMapper.toDto(task);

        // then
        assertThat(actual)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void toDto_shouldHandleNullProjectCorrectly() {
        // given
        UUID taskId = UUID.randomUUID();
        Instant now = Instant.now();

        Task task = new Task();
        task.setId(taskId);
        task.setProject(null); // important
        task.setTitle("Task without project");
        task.setDescription("Desc");
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setCreatedBy("john");
        task.setAssignee("none");
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        TaskDto actual = TaskMapper.toDto(task);

        // then
        assertThat(actual.getProjectId()).isNull();
    }
}
