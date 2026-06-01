package com.azazel.controller;

import com.azazel.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.azazel.security.CustomUserDetails;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    // 캐릭터 이름 추천
    @GetMapping("/character-names")
    public ResponseEntity<List<String>> suggestCharacterNames(
            @RequestParam String genre,
            @RequestParam String personality) {
        return ResponseEntity.ok(aiService.suggestCharacterNames(genre, personality));
    }

    // 스토리 오류 탐지
    @PostMapping("/check-story")
    public ResponseEntity<Map<String, String>> checkStory(@RequestBody Map<String, String> body) {
        String result = aiService.checkStoryErrors(body.get("text"));
        return ResponseEntity.ok(Map.of("result", result));
    }

    // 랜덤 선택지 생성
    @PostMapping("/generate-choices")
    public ResponseEntity<List<String>> generateChoices(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(aiService.generateRandomChoices(body.get("situation")));
    }

    // 세계관 생성
    @PostMapping("/worldbuilding")
    public ResponseEntity<Map<String, String>> generateWorldBuilding(@RequestBody Map<String, String> params) {
        String result = aiService.generateWorldBuilding(params);
        return ResponseEntity.ok(Map.of("result", result));
    }

    // 씬 흐름 분석
    @PostMapping("/detect-flow")
    public ResponseEntity<Map<String, String>> detectFlow(@RequestBody Map<String, String> body) {
        String result = aiService.detectFlowIssues(body.get("sceneJson"));
        return ResponseEntity.ok(Map.of("result", result));
    }
}
