package com.azazel.service;

import com.azazel.domain.entity.Scene;
import com.azazel.dto.response.GamePlayResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.SceneRepository;
import com.azazel.util.ScriptEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 실제 게임 플레이 흐름 처리
 * - 씬 로드, 선택지 처리, 변수 상태 관리 (Redis 기반)
 */
@Service
@RequiredArgsConstructor
public class GamePlayService {

    private final SceneRepository sceneRepository;
    private final ScriptEngine scriptEngine;
    private final RedisTemplate<String, String> redisTemplate;

    private static final long SESSION_TTL_MINUTES = 60;

    /**
     * 씬 로드: scriptData의 set 블록을 적용하고 현재 상태를 반환
     */
    public GamePlayResponse.SceneState loadScene(String sessionId, String sceneId) {
        Scene scene = sceneRepository.findBySceneId(sceneId)
                .orElseThrow(() -> AzazelException.notFound("씬을 찾을 수 없습니다: " + sceneId));

        Map<String, Object> gameState = getGameState(sessionId);
        gameState = scriptEngine.applySetBlock(scene.getScriptData(), gameState);

        // 조건 평가 → 즉시 분기 씬이 있으면 해당 씬으로 리다이렉트
        String nextByCondition = scriptEngine.evaluateConditions(scene.getScriptData(), gameState);
        if (nextByCondition != null) {
            saveGameState(sessionId, gameState);
            return loadScene(sessionId, nextByCondition);
        }

        saveGameState(sessionId, gameState);
        return GamePlayResponse.SceneState.from(scene, gameState);
    }

    /**
     * 선택지 처리: effects 적용 후 다음 씬 반환
     */
    public GamePlayResponse.SceneState choose(String sessionId, Long choiceId) {
        Map<String, Object> gameState = getGameState(sessionId);

        // Choice를 씬에서 찾아 effects 적용
        Scene currentScene = findSceneByChoiceId(choiceId);
        var choiceOpt = currentScene.getChoices().stream()
                .filter(c -> c.getId().equals(choiceId))
                .findFirst()
                .orElseThrow(() -> AzazelException.notFound("선택지를 찾을 수 없습니다."));

        // 조건 검사 (선택지에 condition 있는 경우)
        if (choiceOpt.getCondition() != null && !choiceOpt.getCondition().isBlank()) {
            if (!evaluateChoiceCondition(choiceOpt.getCondition(), gameState)) {
                throw AzazelException.badRequest("이 선택지를 선택할 수 없는 상태입니다.");
            }
        }

        // effects 적용
        gameState = scriptEngine.applyEffects(choiceOpt.getEffects(), gameState);
        saveGameState(sessionId, gameState);

        return loadScene(sessionId, choiceOpt.getNextSceneId());
    }

    /**
     * 게임 상태 초기화 (새 게임 시작)
     */
    public void resetSession(String sessionId) {
        redisTemplate.delete("gamestate:" + sessionId);
    }

    public Map<String, Object> getGameState(String sessionId) {
        String key = "gamestate:" + sessionId;
        Map<Object, Object> raw = redisTemplate.opsForHash().entries(key);
        Map<String, Object> state = new HashMap<>();
        raw.forEach((k, v) -> state.put(String.valueOf(k), v));
        return state;
    }

    // ── helpers ──────────────────────────────────────

    private void saveGameState(String sessionId, Map<String, Object> state) {
        String key = "gamestate:" + sessionId;
        if (!state.isEmpty()) {
            Map<String, String> strMap = new HashMap<>();
            state.forEach((k, v) -> strMap.put(k, String.valueOf(v)));
            redisTemplate.opsForHash().putAll(key, strMap);
            redisTemplate.expire(key, SESSION_TTL_MINUTES, TimeUnit.MINUTES);
        }
    }

    private Scene findSceneByChoiceId(Long choiceId) {
        return sceneRepository.findAll().stream()
                .filter(s -> s.getChoices().stream().anyMatch(c -> c.getId().equals(choiceId)))
                .findFirst()
                .orElseThrow(() -> AzazelException.notFound("해당 선택지의 씬을 찾을 수 없습니다."));
    }

    private boolean evaluateChoiceCondition(String condition, Map<String, Object> state) {
        // 단순 파싱: "hp > 5" 형태
        String[] parts = condition.trim().split("\\s+");
        if (parts.length != 3) return true;
        Object current = state.get(parts[0]);
        if (current == null) return false;
        try {
            double cur = Double.parseDouble(String.valueOf(current));
            double val = Double.parseDouble(parts[2]);
            return switch (parts[1]) {
                case ">"  -> cur > val;
                case ">=" -> cur >= val;
                case "<"  -> cur < val;
                case "<=" -> cur <= val;
                case "==" -> cur == val;
                case "!=" -> cur != val;
                default   -> true;
            };
        } catch (NumberFormatException e) {
            return String.valueOf(current).equals(parts[2]);
        }
    }
}
