package com.azazel.dto.response;

import com.azazel.domain.entity.Scene;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GamePlayResponse {

    @Getter
    @Builder
    public static class SceneState {
        private String sceneId;
        private String backgroundImageUrl;
        private String bgmUrl;
        private List<Map<String, Object>> dialogues;
        private List<ChoiceOption> choices;
        private Map<String, Object> gameState;

        public static SceneState from(Scene scene, Map<String, Object> gameState) {
            return SceneState.builder()
                    .sceneId(scene.getSceneId())
                    .backgroundImageUrl(scene.getBackgroundImageUrl())
                    .bgmUrl(scene.getBgmUrl())
                    .dialogues(scene.getDialogues())
                    .choices(scene.getChoices().stream()
                            .map(c -> ChoiceOption.builder()
                                    .id(c.getId())
                                    .text(c.getText())
                                    .displayOrder(c.getDisplayOrder())
                                    .build())
                            .collect(Collectors.toList()))
                    .gameState(gameState)
                    .build();
        }
    }

    @Getter
    @Builder
    public static class ChoiceOption {
        private Long id;
        private String text;
        private int displayOrder;
    }
}
