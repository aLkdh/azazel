package com.azazel.repository;

import com.azazel.domain.entity.Episode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {
    List<Episode> findByProjectIdOrderByEpisodeNumberAsc(Long projectId);
    boolean existsByProjectIdAndEpisodeNumber(Long projectId, int episodeNumber);
}
