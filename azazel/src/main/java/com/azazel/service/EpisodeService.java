package com.azazel.service;

import com.azazel.domain.entity.Episode;
import com.azazel.domain.entity.Project;
import com.azazel.dto.request.EpisodeRequest;
import com.azazel.dto.response.ProjectResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.EpisodeRepository;
import com.azazel.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EpisodeService {

    private final EpisodeRepository episodeRepository;
    private final ProjectRepository projectRepository;

    @Transactional
    public ProjectResponse.EpisodeInfo createEpisode(Long projectId, Long userId, EpisodeRequest.Create request) {
        Project project = findProject(projectId);
        verifyAccess(project, userId);

        int nextNumber = episodeRepository.findByProjectIdOrderByEpisodeNumberAsc(projectId).size() + 1;

        Episode episode = Episode.builder()
                .project(project)
                .title(request.getTitle())
                .description(request.getDescription())
                .episodeNumber(nextNumber)
                .seasonNumber(request.getSeasonNumber())
                .build();

        return ProjectResponse.EpisodeInfo.from(episodeRepository.save(episode));
    }

    public List<ProjectResponse.EpisodeInfo> getEpisodes(Long projectId) {
        return episodeRepository.findByProjectIdOrderByEpisodeNumberAsc(projectId).stream()
                .map(ProjectResponse.EpisodeInfo::from)
                .toList();
    }

    @Transactional
    public ProjectResponse.EpisodeInfo updateEpisode(Long episodeId, Long userId, EpisodeRequest.Update request) {
        Episode episode = findEpisode(episodeId);
        verifyAccess(episode.getProject(), userId);
        episode.update(request.getTitle(), request.getDescription());
        return ProjectResponse.EpisodeInfo.from(episode);
    }

    @Transactional
    public void publishEpisode(Long episodeId, Long userId) {
        Episode episode = findEpisode(episodeId);
        verifyAccess(episode.getProject(), userId);
        if (episode.getScenes().isEmpty()) {
            throw AzazelException.badRequest("씬이 하나 이상 있어야 에피소드를 공개할 수 있습니다.");
        }
        episode.publish();
    }

    @Transactional
    public void deleteEpisode(Long episodeId, Long userId) {
        Episode episode = findEpisode(episodeId);
        verifyOwner(episode.getProject(), userId);
        episodeRepository.delete(episode);
    }

    // ── helpers ──────────────────────────────────────

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> AzazelException.notFound("작품을 찾을 수 없습니다."));
    }

    private Episode findEpisode(Long id) {
        return episodeRepository.findById(id)
                .orElseThrow(() -> AzazelException.notFound("에피소드를 찾을 수 없습니다."));
    }

    private void verifyAccess(Project project, Long userId) {
        boolean isOwner = project.getOwner().getId().equals(userId);
        boolean isCollab = project.getCollaborators().stream()
                .anyMatch(c -> c.getUser().getId().equals(userId));
        if (!isOwner && !isCollab) {
            throw AzazelException.forbidden("접근 권한이 없습니다.");
        }
    }

    private void verifyOwner(Project project, Long userId) {
        if (!project.getOwner().getId().equals(userId)) {
            throw AzazelException.forbidden("작품 소유자만 이 작업을 수행할 수 있습니다.");
        }
    }
}
