package com.azazel.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "project_collaborators",
        uniqueConstraints = @UniqueConstraint(columnNames = {"project_id", "user_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class ProjectCollaborator extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // EDITOR, VIEWER
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String permission = "EDITOR";
}
