package com.azazel.controller;

import com.azazel.dto.request.ProjectRequest;
import com.azazel.dto.response.ProjectResponse;
import com.azazel.security.CustomUserDetails;
import com.azazel.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    // 작품 목록 (공개)
    @GetMapping
    public ResponseEntity<Page<ProjectResponse.Summary>> getProjects(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(projectService.getPublishedProjects(null, pageable));
    }

    // 작품 상세 (공개)
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse.Detail> getProject(@PathVariable Long projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(projectService.getProject(projectId, null));
    }

    // 내 작품 목록
    @GetMapping("/my")
    public ResponseEntity<List<ProjectResponse.Summary>> getMyProjects(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(projectService.getMyProjects(userDetails.getUserId()));
    }

    // 작품 생성
    @PostMapping
    public ResponseEntity<ProjectResponse.Summary> createProject(
            @Valid @RequestBody ProjectRequest.Create request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.createProject(userDetails.getUserId(), request));
    }

    // 작품 수정
    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse.Summary> updateProject(
            @PathVariable Long projectId,
            @RequestBody ProjectRequest.Update request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(projectService.updateProject(projectId, userDetails.getUserId(), request));
    }

    // 작품 공개
    @PostMapping("/{projectId}/publish")
    public ResponseEntity<Void> publishProject(@PathVariable Long projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        projectService.publishProject(projectId, userDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // 작품 삭제
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long projectId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        projectService.deleteProject(projectId, userDetails.getUserId());
        return ResponseEntity.noContent().build();
    }

    // 협업자 추가
    @PostMapping("/{projectId}/collaborators")
    public ResponseEntity<Void> addCollaborator(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectRequest.AddCollaborator request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        projectService.addCollaborator(projectId, userDetails.getUserId(), request);
        return ResponseEntity.ok().build();
    }
}
