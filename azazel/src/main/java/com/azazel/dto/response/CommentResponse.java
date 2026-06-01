package com.azazel.dto.response;

import com.azazel.domain.entity.Comment;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

public class CommentResponse {

    @Getter
    @Builder
    public static class Info {
        private Long id;
        private Long projectId;
        private String username;
        private String profileImageUrl;
        private String content;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Info from(Comment c) {
            return Info.builder()
                    .id(c.getId())
                    .projectId(c.getProject().getId())
                    .username(c.getUser().getUsername())
                    .profileImageUrl(c.getUser().getProfileImageUrl())
                    .content(c.getContent())
                    .createdAt(c.getCreatedAt())
                    .updatedAt(c.getUpdatedAt())
                    .build();
        }
    }
}
