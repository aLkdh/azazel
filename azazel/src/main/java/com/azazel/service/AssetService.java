package com.azazel.service;

import com.azazel.domain.entity.Asset;
import com.azazel.domain.entity.Project;
import com.azazel.domain.enums.AssetType;
import com.azazel.dto.response.ProjectResponse;
import com.azazel.exception.AzazelException;
import com.azazel.repository.AssetRepository;
import com.azazel.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssetService {

    private final AssetRepository assetRepository;
    private final ProjectRepository projectRepository;
    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucket;

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/png", "image/jpeg", "image/gif"
    );
    private static final Set<String> ALLOWED_AUDIO_TYPES = Set.of(
            "audio/mpeg", "audio/wav", "audio/x-wav"
    );
    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final long MAX_AUDIO_SIZE = 30 * 1024 * 1024; // 30MB

    @Transactional
    public ProjectResponse.AssetInfo uploadAsset(Long projectId, Long userId,
                                                   MultipartFile file, AssetType type,
                                                   String characterName, String expression) {
        Project project = findProject(projectId);
        verifyOwner(project, userId);
        validateFile(file, type);

        String s3Key = buildS3Key(projectId, type, file.getOriginalFilename());
        String fileUrl = uploadToS3(file, s3Key);

        Asset asset = Asset.builder()
                .project(project)
                .name(file.getOriginalFilename())
                .type(type)
                .fileUrl(fileUrl)
                .s3Key(s3Key)
                .fileSize(file.getSize())
                .mimeType(file.getContentType())
                .characterName(characterName)
                .expression(expression)
                .build();

        return ProjectResponse.AssetInfo.from(assetRepository.save(asset));
    }

    public List<ProjectResponse.AssetInfo> getAssets(Long projectId, AssetType type) {
        List<Asset> assets = (type != null)
                ? assetRepository.findByProjectIdAndType(projectId, type)
                : assetRepository.findByProjectId(projectId);
        return assets.stream().map(ProjectResponse.AssetInfo::from).toList();
    }

    @Transactional
    public void deleteAsset(Long assetId, Long userId) {
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> AzazelException.notFound("에셋을 찾을 수 없습니다."));
        verifyOwner(asset.getProject(), userId);

        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(asset.getS3Key())
                .build());

        assetRepository.delete(asset);
    }

    // ── helpers ──────────────────────────────────────

    private void validateFile(MultipartFile file, AssetType type) {
        String contentType = file.getContentType();
        if (type == AssetType.SPRITE || type == AssetType.BACKGROUND) {
            if (!ALLOWED_IMAGE_TYPES.contains(contentType)) {
                throw AzazelException.badRequest("이미지 파일만 업로드 가능합니다. (PNG, JPG, GIF)");
            }
            if (file.getSize() > MAX_IMAGE_SIZE) {
                throw AzazelException.badRequest("이미지 파일 크기는 10MB를 초과할 수 없습니다.");
            }
        } else {
            if (!ALLOWED_AUDIO_TYPES.contains(contentType)) {
                throw AzazelException.badRequest("오디오 파일만 업로드 가능합니다. (MP3, WAV)");
            }
            if (file.getSize() > MAX_AUDIO_SIZE) {
                throw AzazelException.badRequest("오디오 파일 크기는 30MB를 초과할 수 없습니다.");
            }
        }
    }

    private String buildS3Key(Long projectId, AssetType type, String originalFilename) {
        String ext = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        return String.format("projects/%d/%s/%s%s",
                projectId, type.name().toLowerCase(), UUID.randomUUID(), ext);
    }

    private String uploadToS3(MultipartFile file, String key) {
        try {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(key)
                            .contentType(file.getContentType())
                            .contentLength(file.getSize())
                            .build(),
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize())
            );
            return String.format("https://%s.s3.amazonaws.com/%s", bucket, key);
        } catch (IOException e) {
            throw AzazelException.badRequest("파일 업로드에 실패했습니다.");
        }
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> AzazelException.notFound("작품을 찾을 수 없습니다."));
    }

    private void verifyOwner(Project project, Long userId) {
        if (!project.getOwner().getId().equals(userId)) {
            throw AzazelException.forbidden("권한이 없습니다.");
        }
    }
}
