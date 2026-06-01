package com.azazel.service;

import com.azazel.domain.entity.User;
import com.azazel.domain.enums.Role;
import com.azazel.dto.request.AuthRequest;
import com.azazel.dto.response.ProjectResponse.TokenResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.UserRepository;
import com.azazel.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RedisTemplate<String, String> redisTemplate;

    @Transactional
    public TokenResponse signUp(AuthRequest.SignUp request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw AzazelException.conflict("이미 사용 중인 이메일입니다.");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw AzazelException.conflict("이미 사용 중인 사용자명입니다.");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .birthDate(request.getBirthDate())
                .build();

        User saved = userRepository.save(user);
        return generateTokens(saved);
    }

    public TokenResponse login(AuthRequest.Login request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> AzazelException.badRequest("이메일 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw AzazelException.badRequest("이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        if (!user.isActive()) {
            throw AzazelException.forbidden("비활성화된 계정입니다.");
        }

        return generateTokens(user);
    }

    public TokenResponse refresh(AuthRequest.Refresh request) {
        String token = request.getRefreshToken();
        if (!jwtTokenProvider.validateToken(token)) {
            throw AzazelException.badRequest("유효하지 않은 리프레시 토큰입니다.");
        }

        Long userId = jwtTokenProvider.getUserId(token);
        String storedToken = redisTemplate.opsForValue().get("refresh:" + userId);
        if (!token.equals(storedToken)) {
            throw AzazelException.badRequest("리프레시 토큰이 일치하지 않습니다.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> AzazelException.notFound("사용자를 찾을 수 없습니다."));
        return generateTokens(user);
    }

    public void logout(Long userId) {
        redisTemplate.delete("refresh:" + userId);
    }

    private TokenResponse generateTokens(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getRole().name());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        redisTemplate.opsForValue().set(
                "refresh:" + user.getId(),
                refreshToken,
                jwtTokenProvider.getRefreshExpiration(),
                TimeUnit.MILLISECONDS
        );

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }
}
