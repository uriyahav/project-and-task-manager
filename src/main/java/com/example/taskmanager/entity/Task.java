package com.example.taskmanager.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tasks", indexes = {@Index(columnList = "project_id")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {
    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(nullable = false)
    private String title;

    @Column(length = 2048,nullable=false)
    private String description;

    @Enumerated(EnumType.STRING)
    private TaskStatus status = TaskStatus.TODO;

    private String createdBy;
    private String assignee;

    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist public void prePersist(){ createdAt = Instant.now(); updatedAt = createdAt; }
    @PreUpdate public void preUpdate(){ updatedAt = Instant.now(); }
}
