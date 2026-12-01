package com.senox.ott.media;

import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.config.SecurityUser;
import com.senox.ott.creator.CreatorProfile;
import com.senox.ott.creator.CreatorProfileRepository;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/media")
public class MediaController {

    private static final long MAX_VIDEO_BYTES = 20L * 1024L * 1024L * 1024L; // 20 GB per PRD 3.3
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("mp4", "mov", "mkv", "vtt", "srt", "jpg", "jpeg", "png", "webp");

    private final ImageKitService imageKitService;
    private final UploadSessionRepository uploadSessionRepository;
    private final CreatorProfileRepository creatorProfileRepository;

    public MediaController(ImageKitService imageKitService,
                           UploadSessionRepository uploadSessionRepository,
                           CreatorProfileRepository creatorProfileRepository) {
        this.imageKitService = imageKitService;
        this.uploadSessionRepository = uploadSessionRepository;
        this.creatorProfileRepository = creatorProfileRepository;
    }

    public record InitUploadRequest(
            @NotBlank String fileName,
            @NotBlank String mimeType,
            long totalSizeBytes,
            int chunkCount
    ) {}

    public record CompleteUploadRequest(
            long uploadedBytes,
            String imagekitFileId,
            @NotBlank String imagekitUrl
    ) {}

    @GetMapping("/imagekit-auth")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN','ADVERTISER')")
    public ApiResponse<Map<String, Object>> imageKitUploadAuth() {
        return ApiResponse.ok(imageKitService.generateClientUploadAuth());
    }

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN','ADVERTISER')")
    public ApiResponse<Map<String, Object>> uploadDirect(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "/senox/media") String folder) {
        validateFileNameAndSize(file.getOriginalFilename(), file.getSize());
        return ApiResponse.ok("Uploaded to ImageKit.io", imageKitService.uploadFile(file, folder));
    }

    @PostMapping("/upload-sessions")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<UploadSession> initiateChunkedUpload(
            @AuthenticationPrincipal SecurityUser principal,
            @RequestBody InitUploadRequest req) {
        validateFileNameAndSize(req.fileName(), req.totalSizeBytes());
        CreatorProfile creator = creatorProfileRepository.findByUserId(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Creator profile required"));

        UploadSession session = new UploadSession();
        session.setCreatorId(creator.getId());
        session.setFileName(req.fileName().trim());
        session.setMimeType(req.mimeType().trim());
        session.setTotalSizeBytes(req.totalSizeBytes());
        session.setChunkCount(Math.max(1, req.chunkCount()));
        session.setStatus("INITIATED");
        return ApiResponse.ok("Resumable upload session initiated", uploadSessionRepository.save(session));
    }

    @PatchMapping("/upload-sessions/{id}/progress")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<UploadSession> updateChunkProgress(
            @AuthenticationPrincipal SecurityUser principal,
            @PathVariable Long id,
            @RequestBody Map<String, Long> body) {
        UploadSession session = uploadSessionRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Upload session not found"));
        long uploadedBytes = body.getOrDefault("uploadedBytes", session.getUploadedBytes());
        session.setUploadedBytes(Math.min(session.getTotalSizeBytes(), uploadedBytes));
        session.setStatus("UPLOADING");
        return ApiResponse.ok(uploadSessionRepository.save(session));
    }

    @PostMapping("/upload-sessions/{id}/complete")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<UploadSession> completeChunkedUpload(
            @PathVariable Long id,
            @RequestBody CompleteUploadRequest req) {
        UploadSession session = uploadSessionRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Upload session not found"));
        session.setUploadedBytes(req.uploadedBytes() > 0 ? req.uploadedBytes() : session.getTotalSizeBytes());
        session.setImagekitFileId(req.imagekitFileId());
        session.setImagekitUrl(req.imagekitUrl());
        session.setStatus("COMPLETED");
        return ApiResponse.ok("Upload session completed", uploadSessionRepository.save(session));
    }

    @GetMapping("/upload-sessions")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<List<UploadSession>> myUploadSessions(@AuthenticationPrincipal SecurityUser principal) {
        CreatorProfile creator = creatorProfileRepository.findByUserId(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Creator profile not found"));
        return ApiResponse.ok(uploadSessionRepository.findByCreatorIdOrderByCreatedAtDesc(creator.getId()));
    }

    private void validateFileNameAndSize(String fileName, long sizeBytes) {
        if (sizeBytes <= 0 || sizeBytes > MAX_VIDEO_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "File size must be between 1 byte and 20 GB");
        }
        if (fileName != null && fileName.contains(".")) {
            String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Unsupported format ." + ext + ". Allowed: MP4, MOV, MKV, VTT, SRT, JPG, PNG, WEBP");
            }
        }
    }
}
