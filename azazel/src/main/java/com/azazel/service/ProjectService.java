package com.azazel.service;

import com.azazel.domain.entity.*;
import com.azazel.domain.enums.AgeRating;
import com.azazel.domain.enums.Role;
import com.azazel.dto.request.ProjectRequest;
import com.azazel.dto.response.ProjectResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public ProjectResponse.Summary createProject(Long userId, ProjectRequest.Create request) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> AzazelException.notFound("사용자를 찾을 수 없습니다."));

        // 성인 작품은 성인 인증 필요
        if (request.getAgeRating() == AgeRating.ADULT && !owner.isAdultVerified()) {
            throw AzazelException.forbidden("성인 작품 제작을 위해 성인 인증이 필요합니다.");
        }

        Project project = Project.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType())
                .ageRating(request.getAgeRating())
                .tags(request.getTags() != null ? request.getTags() : List.of())
                .owner(owner)
                .build();

        return ProjectResponse.Summary.from(projectRepository.save(project));
    }

    public Page<ProjectResponse.Summary> getPublishedProjects(User currentUser, Pageable pageable) {
        List<AgeRating> allowed = allowedRatings(currentUser);
        return projectRepository.findByPublishedTrueAndAgeRatingIn(allowed, pageable)
                .map(ProjectResponse.Summary::from);
    }

    public ProjectResponse.Detail getProject(Long projectId, User currentUser) {
        Project project = findProject(projectId);

        if (project.getAgeRating() == AgeRating.ADULT) {
            if (currentUser == null || !currentUser.isAdultVerified()) {
                throw AzazelException.forbidden("성인 인증이 필요한 작품입니다.");
            }
        }

        if (!project.isPublished()) {
            if (currentUser == null || !isOwnerOrCollaborator(project, currentUser.getId())) {
                throw AzazelException.forbidden("비공개 작품입니다.");
            }
        }

        project.incrementViewCount();
        return ProjectResponse.Detail.from(project);
    }

    @Transactional
    public ProjectResponse.Summary updateProject(Long projectId, Long userId, ProjectRequest.Update request) {
        Project project = findProject(projectId);
        verifyOwner(project, userId);

        project.update(
                request.getTitle() != null ? request.getTitle() : project.getTitle(),
                request.getDescription() != null ? request.getDescription() : project.getDescription(),
                request.getAgeRating() != null ? request.getAgeRating() : project.getAgeRating(),
                request.getTags() != null ? request.getTags() : project.getTags()
        );

        return ProjectResponse.Summary.from(project);
    }

    @Transactional
    public void publishProject(Long projectId, Long userId) {
        Project project = findProject(projectId);
        verifyOwner(project, userId);

        if (project.getEpisodes().isEmpty()) {
            throw AzazelException.badRequest("에피소드가 하나 이상 있어야 작품을 공개할 수 있습니다.");
        }

        project.publish();
    }

    @Transactional
    public void deleteProject(Long projectId, Long userId) {
        Project project = findProject(projectId);
        verifyOwner(project, userId);
        projectRepository.delete(project);
    }

    @Transactional
    public void addCollaborator(Long projectId, Long ownerId, ProjectRequest.AddCollaborator request) {
        Project project = findProject(projectId);
        verifyOwner(project, ownerId);

        User collaborator = userRepository.findByEmail(request.getUsername())
                .orElseThrow(() -> AzazelException.notFound("사용자를 찾을 수 없습니다."));

        boolean alreadyExists = project.getCollaborators().stream()
                .anyMatch(c -> c.getUser().getId().equals(collaborator.getId()));
        if (alreadyExists) {
            throw AzazelException.conflict("이미 협업자로 등록된 사용자입니다.");
        }

        ProjectCollaborator collab = ProjectCollaborator.builder()
                .project(project)
                .user(collaborator)
                .permission(request.getPermission())
                .build();
        project.getCollaborators().add(collab);
    }

    public List<ProjectResponse.Summary> getMyProjects(Long userId) {
        return projectRepository.findByOwnerId(userId).stream()
                .map(ProjectResponse.Summary::from)
                .toList();
    }

    // ── helpers ──────────────────────────────────────

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> AzazelException.notFound("작품을 찾을 수 없습니다."));
    }

    private void verifyOwner(Project project, Long userId) {
        if (!project.getOwner().getId().equals(userId)) {
            throw AzazelException.forbidden("작품 소유자만 이 작업을 수행할 수 있습니다.");
        }
    }

    private boolean isOwnerOrCollaborator(Project project, Long userId) {
        if (project.getOwner().getId().equals(userId)) return true;
        return project.getCollaborators().stream()
                .anyMatch(c -> c.getUser().getId().equals(userId));
    }

    private List<AgeRating> allowedRatings(User user) {
        if (user != null && (user.isAdultVerified() || user.getRole() == Role.ADMIN)) {
            return List.of(AgeRating.ALL, AgeRating.TEEN, AgeRating.ADULT);
        }
        return List.of(AgeRating.ALL, AgeRating.TEEN);
    }
}
