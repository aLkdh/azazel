package com.azazel.controller;

import com.azazel.dto.request.SceneRequest;
import com.azazel.dto.response.ProjectResponse;
import com.azazel.security.CustomUserDetails;
import com.azazel.service.SceneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SceneController {

    private final SceneService sceneService;

    // 에피소드의 씬 목록
    @GetMapping("/episodes/{episodeId}/scenes")
    public ResponseEntity<List<ProjectResponse.SceneDetail>> getScenes(@PathVariable Long episodeId) {
        return ResponseEntity.ok(sceneService.getScenes(episodeId));
    }

    // 씬 생성
    @PostMapping("/episodes/{episodeId}/scenes")
    public ResponseEntity<ProjectResponse.SceneDetail> createScene(
            @PathVariable Long episodeId,
            @Valid @RequestBody SceneRequest.Create request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sceneService.createScene(episodeId, userDetails.getUserId(), request));
    }

    // 씬 수정
    @PatchMapping("/scenes/{sceneId}")
    public ResponseEntity<ProjectResponse.SceneDetail> updateScene(
            @PathVariable Long sceneId,
            @RequestBody SceneRequest.Update request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(sceneService.updateScene(sceneId, userDetails.getUserId(), request));
    }

    // 씬 삭제
    @DeleteMapping("/scenes/{sceneId}")
    public ResponseEntity<Void> deleteScene(
            @PathVariable Long sceneId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        sceneService.deleteScene(sceneId, userDetails.getUserId());
        return ResponseEntity.noContent().build();
    }

    // 선택지 추가
    @PostMapping("/scenes/{sceneId}/choices")
    public ResponseEntity<ProjectResponse.ChoiceInfo> addChoice(
            @PathVariable Long sceneId,
            @Valid @RequestBody SceneRequest.AddChoice request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sceneService.addChoice(sceneId, userDetails.getUserId(), request));
    }
}
