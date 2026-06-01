package com.azazel.dto.response;

import com.azazel.domain.entity.*;
import com.azazel.domain.enums.*;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ProjectResponse {

    @Getter
    @Builder
    public static class TokenResponse {
        private String accessToken;
        private String refreshToken;
        private Long userId;
        private String username;
        private String role;
    }

    @Getter
    @Builder
    public static class Summary {
        private Long id;
        private String title;
        private String description;
        private String thumbnailUrl;
        private ProjectType type;
        private AgeRating ageRating;
        private String ownerUsername;
        private List<String> tags;
        private int viewCount;
        private int likeCount;
        private int episodeCount;
        private LocalDateTime createdAt;

        public static Summary from(Project p) {
            return Summary.builder()
                    .id(p.getId())
                    .title(p.getTitle())
                    .description(p.getDescription())
                    .thumbnailUrl(p.getThumbnailUrl())
                    .type(p.getType())
                    .ageRating(p.getAgeRating())
                    .ownerUsername(p.getOwner().getUsername())
                    .tags(p.getTags())
                    .viewCount(p.getViewCount())
                    .likeCount(p.getLikeCount())
                    .episodeCount(p.getEpisodes().size())
                    .createdAt(p.getCreatedAt())
                    .build();
        }
    }

    @Getter
    @Builder
    public static class Detail {
        private Long id;
        private String title;
        private String description;
        private String thumbnailUrl;
        private ProjectType type;
        private AgeRating ageRating;
        private String ownerUsername;
        private List<String> tags;
        private List<EpisodeInfo> episodes;
        private int viewCount;
        private int likeCount;
        private LocalDateTime createdAt;

        public static Detail from(Project p) {
            return Detail.builder()
                    .id(p.getId())
                    .title(p.getTitle())
                    .description(p.getDescription())
                    .thumbnailUrl(p.getThumbnailUrl())
                    .type(p.getType())
                    .ageRating(p.getAgeRating())
                    .ownerUsername(p.getOwner().getUsername())
                    .tags(p.getTags())
                    .episodes(p.getEpisodes().stream()
                            .filter(Episode::isPublished)
                            .map(EpisodeInfo::from)
                            .collect(Collectors.toList()))
                    .viewCount(p.getViewCount())
                    .likeCount(p.getLikeCount())
                    .createdAt(p.getCreatedAt())
                    .build();
        }
    }

    @Getter
    @Builder
    public static class EpisodeInfo {
        private Long id;
        private String title;
        private int episodeNumber;
        private Integer seasonNumber;
        private int sceneCount;
        private LocalDateTime createdAt;

        public static EpisodeInfo from(Episode e) {
            return EpisodeInfo.builder()
                    .id(e.getId())
                    .title(e.getTitle())
                    .episodeNumber(e.getEpisodeNumber())
                    .seasonNumber(e.getSeasonNumber())
                    .sceneCount(e.getScenes().size())
                    .createdAt(e.getCreatedAt())
                    .build();
        }
    }

    @Getter
    @Builder
    public static class SceneDetail {
        private Long id;
        private String sceneId;
        private int sceneOrder;
        private String backgroundImageUrl;
        private String bgmUrl;
        private List<Map<String, Object>> dialogues;
        private Map<String, Object> scriptData;
        private List<ChoiceInfo> choices;

        public static SceneDetail from(Scene s) {
            return SceneDetail.builder()
                    .id(s.getId())
                    .sceneId(s.getSceneId())
                    .sceneOrder(s.getSceneOrder())
                    .backgroundImageUrl(s.getBackgroundImageUrl())
                    .bgmUrl(s.getBgmUrl())
                    .dialogues(s.getDialogues())
                    .scriptData(s.getScriptData())
                    .choices(s.getChoices().stream()
                            .map(ChoiceInfo::from)
                            .collect(Collectors.toList()))
                    .build();
        }
    }

    @Getter
    @Builder
    public static class ChoiceInfo {
        private Long id;
        private String text;
        private String nextSceneId;
        private String condition;
        private String effects;
        private int displayOrder;

        public static ChoiceInfo from(Choice c) {
            return ChoiceInfo.builder()
                    .id(c.getId())
                    .text(c.getText())
                    .nextSceneId(c.getNextSceneId())
                    .condition(c.getCondition())
                    .effects(c.getEffects())
                    .displayOrder(c.getDisplayOrder())
                    .build();
        }
    }

    @Getter
    @Builder
    public static class AssetInfo {
        private Long id;
        private String name;
        private AssetType type;
        private String fileUrl;
        private String characterName;
        private String expression;

        public static AssetInfo from(Asset a) {
            return AssetInfo.builder()
                    .id(a.getId())
                    .name(a.getName())
                    .type(a.getType())
                    .fileUrl(a.getFileUrl())
                    .characterName(a.getCharacterName())
                    .expression(a.getExpression())
                    .build();
        }
    }
}
