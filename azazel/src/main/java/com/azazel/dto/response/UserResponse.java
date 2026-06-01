package com.azazel.dto.response;

import com.azazel.domain.entity.User;
import com.azazel.domain.enums.Role;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

public class UserResponse {

    @Getter
    @Builder
    public static class Profile {
        private Long id;
        private String username;
        private String email;
        private String bio;
        private String profileImageUrl;
        private Role role;
        private boolean adultVerified;
        private int projectCount;
        private LocalDateTime createdAt;

        public static Profile from(User u) {
            return Profile.builder()
                    .id(u.getId())
                    .username(u.getUsername())
                    .email(u.getEmail())
                    .bio(u.getBio())
                    .profileImageUrl(u.getProfileImageUrl())
                    .role(u.getRole())
                    .adultVerified(u.isAdultVerified())
                    .projectCount(u.getProjects().size())
                    .createdAt(u.getCreatedAt())
                    .build();
        }
    }
}
