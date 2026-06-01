package com.azazel.dto.response;

import com.azazel.domain.entity.ProjectDocument;
import com.azazel.domain.enums.AgeRating;
import com.azazel.domain.enums.ProjectType;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

public class SearchResponse {

    @Getter
    @Builder
    public static class ProjectResult {
        private String id;
        private String title;
        private String description;
        private String ownerUsername;
        private List<String> tags;
        private ProjectType type;
        private AgeRating ageRating;
        private int viewCount;
        private int likeCount;

        public static ProjectResult from(ProjectDocument doc) {
            return ProjectResult.builder()
                    .id(doc.getId())
                    .title(doc.getTitle())
                    .description(doc.getDescription())
                    .ownerUsername(doc.getOwnerUsername())
                    .tags(doc.getTags())
                    .type(doc.getType())
                    .ageRating(doc.getAgeRating())
                    .viewCount(doc.getViewCount())
                    .likeCount(doc.getLikeCount())
                    .build();
        }
    }
}
