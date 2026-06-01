package com.azazel.controller;

import com.azazel.domain.enums.AssetType;
import com.azazel.dto.response.ProjectResponse;
import com.azazel.security.CustomUserDetails;
import com.azazel.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @GetMapping
    public ResponseEntity<List<ProjectResponse.AssetInfo>> getAssets(
            @PathVariable Long projectId,
            @RequestParam(required = false) AssetType type) {
        return ResponseEntity.ok(assetService.getAssets(projectId, type));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse.AssetInfo> uploadAsset(
            @PathVariable Long projectId,
            @RequestParam("file") MultipartFile file,
            @RequestParam AssetType type,
            @RequestParam(required = false) String characterName,
            @RequestParam(required = false) String expression,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                assetService.uploadAsset(projectId, userDetails.getUserId(),
                        file, type, characterName, expression)
        );
    }

    @DeleteMapping("/{assetId}")
    public ResponseEntity<Void> deleteAsset(
            @PathVariable Long projectId,
            @PathVariable Long assetId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        assetService.deleteAsset(assetId, userDetails.getUserId());
        return ResponseEntity.noContent().build();
    }
}
