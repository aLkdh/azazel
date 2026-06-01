package com.azazel.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

import java.util.List;
import java.util.Map;

public class SceneRequest {

    @Getter
    public static class Create {
        @NotBlank
        private String sceneId;
        private String backgroundImageUrl;
        private String bgmUrl;
        private List<Map<String, Object>> dialogues;
        private Map<String, Object> scriptData;
    }

    @Getter
    public static class Update {
        private String backgroundImageUrl;
        private String bgmUrl;
        private List<Map<String, Object>> dialogues;
        private Map<String, Object> scriptData;
    }

    @Getter
    public static class AddChoice {
        @NotBlank
        private String text;
        @NotBlank
        private String nextSceneId;
        private String condition;
        private String effects;
        private int displayOrder;
    }
}
