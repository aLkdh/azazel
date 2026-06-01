package com.azazel.service;

import com.azazel.exception.AzazelException;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.model}")
    private String model;

    /**
     * 캐릭터 이름 추천
     */
    public List<String> suggestCharacterNames(String genre, String personality) {
        String prompt = String.format(
                "비주얼노벨 장르: %s, 캐릭터 성격: %s\n" +
                "이 캐릭터에 어울리는 한국 이름 5개를 JSON 배열 형식으로만 반환해줘. 예: [\"이름1\",\"이름2\"]",
                genre, personality
        );
        String response = callAi(prompt);
        // 간단 파싱 (실 서비스에서는 Jackson 사용)
        response = response.trim().replaceAll("[\\[\\]\"]", "");
        return List.of(response.split(",\\s*"));
    }

    /**
     * 스토리 오탈자 및 오류 탐지
     */
    public String checkStoryErrors(String storyText) {
        String prompt =
                "다음 비주얼노벨 대사 텍스트에서 오탈자, 말투 불일치, 문법 오류를 찾아 지적해줘.\n" +
                "없으면 '문제 없음'이라고 답해줘.\n\n텍스트:\n" + storyText;
        return callAi(prompt);
    }

    /**
     * 랜덤 선택지 자동 생성
     */
    public List<String> generateRandomChoices(String situation) {
        String prompt = String.format(
                "비주얼노벨 상황: %s\n" +
                "이 상황에서 플레이어가 선택할 수 있는 선택지 3개를 JSON 배열로만 반환해줘.",
                situation
        );
        String response = callAi(prompt);
        response = response.trim().replaceAll("[\\[\\]\"]", "");
        return List.of(response.split(",\\s*"));
    }

    /**
     * 세계관 설정 보조
     */
    public String generateWorldBuilding(Map<String, String> params) {
        String genre = params.getOrDefault("genre", "판타지");
        String theme = params.getOrDefault("theme", "모험");
        String prompt = String.format(
                "장르: %s, 테마: %s 인 비주얼노벨의 세계관 설정을 간략하게 작성해줘. " +
                "등장 세력, 지역, 갈등 요소를 포함해서 500자 이내로.",
                genre, theme
        );
        return callAi(prompt);
    }

    /**
     * 선택지 흐름 이상 감지
     */
    public String detectFlowIssues(String sceneJson) {
        String prompt =
                "다음은 비주얼노벨의 씬 JSON 데이터야. 선택지 흐름에서 막힌 경로, 순환 참조, 도달 불가 씬 등 " +
                "이상한 부분을 찾아서 한국어로 설명해줘.\n\n" + sceneJson;
        return callAi(prompt);
    }

    // ── 내부 AI 호출 ──────────────────────────────────────

    private String callAi(String userPrompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw AzazelException.badRequest("AI 기능이 설정되지 않았습니다.");
        }

        try {
            OpenAiService service = new OpenAiService(apiKey);
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model(model)
                    .messages(List.of(
                            new ChatMessage("system", "당신은 비주얼노벨 제작을 도와주는 AI 어시스턴트입니다."),
                            new ChatMessage("user", userPrompt)
                    ))
                    .maxTokens(1000)
                    .temperature(0.7)
                    .build();

            return service.createChatCompletion(request)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();
        } catch (Exception e) {
            log.error("AI 호출 실패", e);
            throw AzazelException.badRequest("AI 요청 처리 중 오류가 발생했습니다.");
        }
    }
}
