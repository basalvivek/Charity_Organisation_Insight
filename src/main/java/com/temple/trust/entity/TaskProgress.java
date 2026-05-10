package com.temple.trust.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "task_progress")
@Getter @Setter
public class TaskProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Column(nullable = false)
    private Integer progressPercent; // 0–100

    @Column(length = 500)
    private String note;

    @Column(updatable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(length = 50)
    private String updatedBy;
}
