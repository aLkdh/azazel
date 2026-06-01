package com.azazel.repository;

import com.azazel.domain.entity.Scene;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SceneRepository extends JpaRepository<Scene, Long> {
    List<Scene> findByEpisodeIdOrderBySceneOrderAsc(Long episodeId);
    Optional<Scene> findBySceneId(String sceneId);
    boolean existsBySceneId(String sceneId);
}
