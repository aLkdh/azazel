package com.azazel.controller;

import com.azazel.dto.request.EpisodeRequest;
import com.azazel.dto.response.ProjectResponse;
import com.azazel.security.CustomUserDetails;
import com.azazel.service.EpisodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/episodes")
@RequiredArgsConstructor
public class EpisodeController {

    private final EpisodeService episodeService;

    @GetMapping
    public ResponseEntity<List<ProjectResponse.EpisodeInfo>> getEpisodes(@PathVariable Long projectId) {
        return ResponseEntity.ok(episodeService.getEpisodes(projectId));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse.EpisodeInfo> createEpisode(
            @PathVariable Long projectId,
            @Valid @RequestBody EpisodeRequest.Create request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(episodeService.createEpisode(projectId, userDetails.getUserId(), request));
    }

    @PatchMapping("/{episodeId}")
    public ResponseEntity<ProjectResponse.EpisodeInfo> updateEpisode(
            @PathVariable Long projectId,
            @PathVariable Long episodeId,
            @RequestBody EpisodeRequest.Update request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(episodeService.updateEpisode(episodeId, userDetails.getUserId(), request));
    }

    @PostMapping("/{episodeId}/publish")
    public ResponseEntity<Void> publishEpisode(
            @PathVariable Long projectId,
            @PathVariable Long episodeId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        episodeService.publishEpisode(episodeId, userDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{episodeId}")
    public ResponseEntity<Void> deleteEpisode(
            @PathVariable Long projectId,
            @PathVariable Long episodeId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        episodeService.deleteEpisode(episodeId, userDetails.getUserId());
        return ResponseEntity.noContent().build();
    }
}
