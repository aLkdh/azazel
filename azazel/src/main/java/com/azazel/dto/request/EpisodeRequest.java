package com.azazel.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

public class EpisodeRequest {

    @Getter
    public static class Create {
        @NotBlank(message = "에피소드 제목은 필수입니다.")
        @Size(max = 100)
        private String title;

        @Size(max = 500)
        private String description;

        private Integer seasonNumber;
    }

    @Getter
    public static class Update {
        @Size(max = 100)
        private String title;

        @Size(max = 500)
        private String description;
    }
}
