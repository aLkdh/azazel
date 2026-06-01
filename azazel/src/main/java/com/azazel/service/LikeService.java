package com.azazel.service;

import com.azazel.domain.entity.Project;
import com.azazel.domain.entity.ProjectLike;
import com.azazel.domain.entity.User;
import com.azazel.exception.AzazelException;
import com.azazel.repository.ProjectLikeRepository;
import com.azazel.repository.ProjectRepository;
import com.azazel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final ProjectLikeRepository likeRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    /**
     * 좋아요 토글 (누르면 추가, 다시 누르면 취소)
     * @return liked: true = 좋아요 추가됨, false = 취소됨
     */
    @Transactional
    public Map<String, Object> toggleLike(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> AzazelException.notFound("작품을 찾을 수 없습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AzazelException.notFound("사용자를 찾을 수 없습니다."));

        Optional<ProjectLike> existing = likeRepository.findByProjectIdAndUserId(projectId, userId);

        if (existing.isPresent()) {
            likeRepository.delete(existing.get());
            project.decrementLikeCount();
            return Map.of("liked", false, "likeCount", project.getLikeCount());
        } else {
            likeRepository.save(ProjectLike.builder().project(project).user(user).build());
            project.incrementLikeCount();
            return Map.of("liked", true, "likeCount", project.getLikeCount());
        }
    }

    public boolean isLiked(Long projectId, Long userId) {
        return likeRepository.existsByProjectIdAndUserId(projectId, userId);
    }
}
