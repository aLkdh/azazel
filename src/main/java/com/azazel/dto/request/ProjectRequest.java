package com.azazel.dto.request;

import com.azazel.domain.enums.AgeRating;
import com.azazel.domain.enums.ProjectType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.util.List;

public class ProjectRequest {

    @Getter
    public static class Create {
        @NotBlank(message = "작품 제목은 필수입니다.")
        @Size(max = 100)
        private String title;

        @Size(max = 1000)
        private String description;

        private ProjectType type = ProjectType.SHORT;
        private AgeRating ageRating = AgeRating.ALL;
        private List<String> tags;
    }

    @Getter
    public static class Update {
        @Size(max = 100)
        private String title;

        @Size(max = 1000)
        private String description;

        private AgeRating ageRating;
        private List<String> tags;
    }

    @Getter
    public static class AddCollaborator {
        @NotBlank
        private String username;
        private String permission = "EDITOR";
    }
}
