package com.azazel.controller;

import com.azazel.security.CustomUserDetails;
import com.azazel.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/projects/{projectId}/like")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    /** 좋아요 토글 */
    @PostMapping
    public ResponseEntity<Map<String, Object>> toggleLike(
            @PathVariable Long projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(likeService.toggleLike(projectId, userDetails.getUserId()));
    }

    /** 좋아요 여부 조회 */
    @GetMapping
    public ResponseEntity<Map<String, Object>> isLiked(
            @PathVariable Long projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean liked = likeService.isLiked(projectId, userDetails.getUserId());
        return ResponseEntity.ok(Map.of("liked", liked));
    }
}
