package com.azazel.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;

import java.time.LocalDate;

public class AuthRequest {

    @Getter
    public static class SignUp {
        @NotBlank(message = "사용자명은 필수입니다.")
        @Size(min = 2, max = 20, message = "사용자명은 2~20자여야 합니다.")
        @Pattern(regexp = "^[a-zA-Z0-9_가-힣]+$", message = "사용자명에 특수문자를 사용할 수 없습니다.")
        private String username;

        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "유효한 이메일 형식이 아닙니다.")
        private String email;

        @NotBlank(message = "비밀번호는 필수입니다.")
        @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
        private String password;

        private LocalDate birthDate;
    }

    @Getter
    public static class Login {
        @NotBlank(message = "이메일은 필수입니다.")
        private String email;

        @NotBlank(message = "비밀번호는 필수입니다.")
        private String password;
    }

    @Getter
    public static class Refresh {
        @NotBlank
        private String refreshToken;
    }
}
