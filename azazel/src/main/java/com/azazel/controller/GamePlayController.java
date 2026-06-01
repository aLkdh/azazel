package com.azazel.controller;

import com.azazel.dto.response.GamePlayResponse;
import com.azazel.service.GamePlayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * 비주얼노벨 실제 플레이 API
 * 세션 ID는 클라이언트가 발급받아 헤더 또는 파라미터로 전달
 */
@RestController
@RequestMapping("/api/play")
@RequiredArgsConstructor
public class GamePlayController {

    private final GamePlayService gamePlayService;

    /** 새 세션 발급 */
    @PostMapping("/session")
    public ResponseEntity<Map<String, String>> createSession() {
        String sessionId = UUID.randomUUID().toString();
        return ResponseEntity.ok(Map.of("sessionId", sessionId));
    }

    /** 씬 로드 */
    @GetMapping("/scene/{sceneId}")
    public ResponseEntity<GamePlayResponse.SceneState> loadScene(
            @PathVariable String sceneId,
            @RequestHeader("X-Session-Id") String sessionId) {
        return ResponseEntity.ok(gamePlayService.loadScene(sessionId, sceneId));
    }

    /** 선택지 선택 */
    @PostMapping("/choice/{choiceId}")
    public ResponseEntity<GamePlayResponse.SceneState> choose(
            @PathVariable Long choiceId,
            @RequestHeader("X-Session-Id") String sessionId) {
        return ResponseEntity.ok(gamePlayService.choose(sessionId, choiceId));
    }

    /** 현재 게임 상태 조회 */
    @GetMapping("/state")
    public ResponseEntity<Map<String, Object>> getState(
            @RequestHeader("X-Session-Id") String sessionId) {
        return ResponseEntity.ok(gamePlayService.getGameState(sessionId));
    }

    /** 게임 초기화 */
    @DeleteMapping("/session")
    public ResponseEntity<Void> resetSession(
            @RequestHeader("X-Session-Id") String sessionId) {
        gamePlayService.resetSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}
