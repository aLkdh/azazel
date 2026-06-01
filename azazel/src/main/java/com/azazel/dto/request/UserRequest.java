package com.azazel.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.time.LocalDate;

public class UserRequest {

    @Getter
    public static class UpdateProfile {
        @Size(max = 200)
        private String bio;
        private String profileImageUrl;
    }

    @Getter
    public static class ChangePassword {
        @NotBlank
        private String currentPassword;

        @NotBlank
        @Size(min = 8)
        private String newPassword;
    }

    @Getter
    public static class VerifyAdult {
        @NotNull(message = "생년월일은 필수입니다.")
        private LocalDate birthDate;
    }
}
