package com.azazel.service;

import com.azazel.domain.entity.*;
import com.azazel.dto.request.SceneRequest;
import com.azazel.dto.response.ProjectResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SceneService {

    private final EpisodeRepository episodeRepository;
    private final SceneRepository sceneRepository;

    @Transactional
    public ProjectResponse.SceneDetail createScene(Long episodeId, Long userId, SceneRequest.Create request) {
        Episode episode = findEpisode(episodeId);
        verifyProjectAccess(episode.getProject(), userId);

        if (sceneRepository.existsBySceneId(request.getSceneId())) {
            throw AzazelException.conflict("이미 사용 중인 씬 ID입니다: " + request.getSceneId());
        }

        int order = episode.getScenes().size() + 1;

        Scene scene = Scene.builder()
                .episode(episode)
                .sceneId(request.getSceneId())
                .sceneOrder(order)
                .backgroundImageUrl(request.getBackgroundImageUrl())
                .bgmUrl(request.getBgmUrl())
                .dialogues(request.getDialogues())
                .scriptData(request.getScriptData())
                .build();

        return ProjectResponse.SceneDetail.from(sceneRepository.save(scene));
    }

    public List<ProjectResponse.SceneDetail> getScenes(Long episodeId) {
        return sceneRepository.findByEpisodeIdOrderBySceneOrderAsc(episodeId).stream()
                .map(ProjectResponse.SceneDetail::from)
                .toList();
    }

    @Transactional
    public ProjectResponse.SceneDetail updateScene(Long sceneId, Long userId, SceneRequest.Update request) {
        Scene scene = findScene(sceneId);
        verifyProjectAccess(scene.getEpisode().getProject(), userId);

        scene.update(
                request.getBackgroundImageUrl(),
                request.getBgmUrl(),
                request.getDialogues(),
                request.getScriptData()
        );

        return ProjectResponse.SceneDetail.from(scene);
    }

    @Transactional
    public ProjectResponse.ChoiceInfo addChoice(Long sceneId, Long userId, SceneRequest.AddChoice request) {
        Scene scene = findScene(sceneId);
        verifyProjectAccess(scene.getEpisode().getProject(), userId);

        Choice choice = Choice.builder()
                .scene(scene)
                .text(request.getText())
                .nextSceneId(request.getNextSceneId())
                .condition(request.getCondition())
                .effects(request.getEffects())
                .displayOrder(request.getDisplayOrder())
                .build();

        scene.getChoices().add(choice);
        sceneRepository.save(scene);

        return ProjectResponse.ChoiceInfo.from(choice);
    }

    @Transactional
    public void deleteScene(Long sceneId, Long userId) {
        Scene scene = findScene(sceneId);
        verifyProjectAccess(scene.getEpisode().getProject(), userId);
        sceneRepository.delete(scene);
    }

    // ── helpers ──────────────────────────────────────

    private Episode findEpisode(Long id) {
        return episodeRepository.findById(id)
                .orElseThrow(() -> AzazelException.notFound("에피소드를 찾을 수 없습니다."));
    }

    private Scene findScene(Long id) {
        return sceneRepository.findById(id)
                .orElseThrow(() -> AzazelException.notFound("씬을 찾을 수 없습니다."));
    }

    private void verifyProjectAccess(Project project, Long userId) {
        boolean isOwner = project.getOwner().getId().equals(userId);
        boolean isCollaborator = project.getCollaborators().stream()
                .anyMatch(c -> c.getUser().getId().equals(userId));
        if (!isOwner && !isCollaborator) {
            throw AzazelException.forbidden("접근 권한이 없습니다.");
        }
    }
}
