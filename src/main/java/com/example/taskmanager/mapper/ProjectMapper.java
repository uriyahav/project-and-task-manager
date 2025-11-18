package com.example.taskmanager.mapper;

import com.example.taskmanager.dto.ProjectDto;
import com.example.taskmanager.entity.Project;

public final class ProjectMapper {
    private ProjectMapper(){}
    public static ProjectDto toDto(Project p){
        if(p==null) return null;
        return ProjectDto.builder()
                .id(p.getId())
                .name(p.getName())
                .description(p.getDescription())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt()).build();
    }
}
