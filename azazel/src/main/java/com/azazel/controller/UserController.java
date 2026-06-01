package com.azazel.controller;

import com.azazel.dto.request.UserRequest;
import com.azazel.dto.response.UserResponse;
import com.azazel.security.CustomUserDetails;
import com.azazel.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 내 프로필 조회 */
    @GetMapping("/me")
    public ResponseEntity<UserResponse.Profile> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(userService.getProfile(userDetails.getUserId()));
    }

    /** 사용자명으로 공개 프로필 조회 */
    @GetMapping("/{username}")
    public ResponseEntity<UserResponse.Profile> getUserProfile(@PathVariable String username) {
        return ResponseEntity.ok(userService.getProfileByUsername(username));
    }

    /** 프로필 수정 */
    @PatchMapping("/me")
    public ResponseEntity<UserResponse.Profile> updateProfile(
            @RequestBody UserRequest.UpdateProfile request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(userService.updateProfile(userDetails.getUserId(), request));
    }

    /** 성인 인증 */
    @PostMapping("/me/adult-verify")
    public ResponseEntity<Void> verifyAdult(
            @Valid @RequestBody UserRequest.VerifyAdult request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        userService.verifyAdult(userDetails.getUserId(), request.getBirthDate());
        return ResponseEntity.ok().build();
    }

    /** 계정 탈퇴 */
    @DeleteMapping("/me")
    public ResponseEntity<Void> deactivate(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        userService.deactivateAccount(userDetails.getUserId());
        return ResponseEntity.noContent().build();
    }
}
