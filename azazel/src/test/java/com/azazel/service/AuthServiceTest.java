package com.azazel.service;

import com.azazel.domain.entity.User;
import com.azazel.dto.request.AuthRequest;
import com.azazel.dto.response.ProjectResponse.TokenResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.UserRepository;
import com.azazel.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtTokenProvider jwtTokenProvider;
    @Mock RedisTemplate<String, String> redisTemplate;
    @Mock ValueOperations<String, String> valueOps;

    @InjectMocks AuthService authService;

    @BeforeEach
    void setUp() {
        given(redisTemplate.opsForValue()).willReturn(valueOps);
    }

    @Test
    @DisplayName("회원가입 성공")
    void signUp_success() {
        // given
        AuthRequest.SignUp request = new AuthRequest.SignUp();
        setField(request, "username", "testuser");
        setField(request, "email", "test@test.com");
        setField(request, "password", "password123!");

        given(userRepository.existsByEmail(anyString())).willReturn(false);
        given(userRepository.existsByUsername(anyString())).willReturn(false);
        given(passwordEncoder.encode(anyString())).willReturn("encodedPw");

        User savedUser = User.builder().id(1L).username("testuser")
                .email("test@test.com").password("encodedPw").build();
        given(userRepository.save(any())).willReturn(savedUser);
        given(jwtTokenProvider.generateAccessToken(anyLong(), anyString())).willReturn("access_token");
        given(jwtTokenProvider.generateRefreshToken(anyLong())).willReturn("refresh_token");
        given(jwtTokenProvider.getRefreshExpiration()).willReturn(604800000L);

        // when
        TokenResponse response = authService.signUp(request);

        // then
        assertThat(response.getAccessToken()).isEqualTo("access_token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh_token");
        assertThat(response.getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("회원가입 실패 - 이메일 중복")
    void signUp_duplicateEmail() {
        // given
        AuthRequest.SignUp request = new AuthRequest.SignUp();
        setField(request, "email", "dup@test.com");
        setField(request, "username", "user");
        setField(request, "password", "pass1234!");

        given(userRepository.existsByEmail(anyString())).willReturn(true);

        // when / then
        assertThatThrownBy(() -> authService.signUp(request))
                .isInstanceOf(AzazelException.class)
                .hasMessageContaining("이메일");
    }

    @Test
    @DisplayName("로그인 성공")
    void login_success() {
        // given
        AuthRequest.Login request = new AuthRequest.Login();
        setField(request, "email", "test@test.com");
        setField(request, "password", "password123!");

        User user = User.builder().id(1L).username("testuser")
                .email("test@test.com").password("encodedPw").build();

        given(userRepository.findByEmail("test@test.com")).willReturn(Optional.of(user));
        given(passwordEncoder.matches(anyString(), anyString())).willReturn(true);
        given(jwtTokenProvider.generateAccessToken(anyLong(), anyString())).willReturn("access_token");
        given(jwtTokenProvider.generateRefreshToken(anyLong())).willReturn("refresh_token");
        given(jwtTokenProvider.getRefreshExpiration()).willReturn(604800000L);

        // when
        TokenResponse response = authService.login(request);

        // then
        assertThat(response.getAccessToken()).isNotBlank();
    }

    @Test
    @DisplayName("로그인 실패 - 비밀번호 불일치")
    void login_wrongPassword() {
        // given
        AuthRequest.Login request = new AuthRequest.Login();
        setField(request, "email", "test@test.com");
        setField(request, "password", "wrongpassword");

        User user = User.builder().id(1L).username("testuser")
                .email("test@test.com").password("encodedPw").build();

        given(userRepository.findByEmail(anyString())).willReturn(Optional.of(user));
        given(passwordEncoder.matches(anyString(), anyString())).willReturn(false);

        // when / then
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(AzazelException.class)
                .hasMessageContaining("비밀번호");
    }

    // 리플렉션 없이 Setter 없는 DTO 필드 세팅 헬퍼
    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
