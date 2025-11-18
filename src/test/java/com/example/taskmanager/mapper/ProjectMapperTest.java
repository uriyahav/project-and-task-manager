package com.example.taskmanager.mapper;

import com.example.taskmanager.dto.ProjectDto;
import com.example.taskmanager.entity.Project;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectMapperTest {

     @Test
    void toDto_shouldMapFieldsCorrectly() {
        Instant now = Instant.now();
        UUID projectId = UUID.randomUUID();

        Project p = new Project();
        p.setId(projectId);
        p.setName("Project A");
        p.setDescription("Desc");
        p.setCreatedAt(now);
        p.setUpdatedAt(now);

        ProjectDto dto = ProjectMapper.toDto(p);

        assertThat(dto.getId()).isEqualTo(projectId);
        assertThat(dto.getName()).isEqualTo("Project A");
        assertThat(dto.getDescription()).isEqualTo("Desc");
        assertThat(dto.getCreatedAt()).isEqualTo(now);
        assertThat(dto.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    void toDto_whenNull_shouldReturnNull() {
        assertThat(ProjectMapper.toDto(null)).isNull();
    }
}
