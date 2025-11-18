package com.example.taskmanager.mapper;

import com.example.taskmanager.dto.TaskDto;
import com.example.taskmanager.entity.Task;

public final class TaskMapper {
    private TaskMapper(){}
    public static TaskDto toDto(Task t){
        if(t==null) return null;
        return TaskDto.builder()
                .id(t.getId())
                .projectId(t.getProject()!=null?t.getProject().getId():null)
                .title(t.getTitle())
                .description(t.getDescription())
                .status(t.getStatus())
                .createdBy(t.getCreatedBy())
                .assignee(t.getAssignee())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt()).build();
    }
}
