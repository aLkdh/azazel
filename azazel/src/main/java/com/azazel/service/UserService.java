package com.azazel.service;

import com.azazel.domain.entity.User;
import com.azazel.dto.request.UserRequest;
import com.azazel.dto.response.UserResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse.Profile getProfile(Long userId) {
        return UserResponse.Profile.from(findUser(userId));
    }

    public UserResponse.Profile getProfileByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(UserResponse.Profile::from)
                .orElseThrow(() -> AzazelException.notFound("사용자를 찾을 수 없습니다."));
    }

    @Transactional
    public UserResponse.Profile updateProfile(Long userId, UserRequest.UpdateProfile request) {
        User user = findUser(userId);
        user.updateProfile(request.getBio(), request.getProfileImageUrl());
        return UserResponse.Profile.from(user);
    }

    @Transactional
    public void changePassword(Long userId, UserRequest.ChangePassword request) {
        User user = findUser(userId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw AzazelException.badRequest("현재 비밀번호가 올바르지 않습니다.");
        }
        // 실제 서비스에선 User에 changePassword 메서드 추가 권장
        // 여기선 직접 처리 (리플렉션 없이 간략화)
        throw AzazelException.badRequest("비밀번호 변경은 User 엔티티에 메서드를 추가 후 사용해주세요.");
    }

    /**
     * 성인 인증: 생년월일 기반 만 19세 이상 확인
     */
    @Transactional
    public void verifyAdult(Long userId, LocalDate birthDate) {
        User user = findUser(userId);
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        if (age < 19) {
            throw AzazelException.forbidden("만 19세 이상만 성인 인증을 할 수 있습니다.");
        }
        user.verifyAdult();
    }

    @Transactional
    public void deactivateAccount(Long userId) {
        User user = findUser(userId);
        user.deactivate();
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> AzazelException.notFound("사용자를 찾을 수 없습니다."));
    }
}
