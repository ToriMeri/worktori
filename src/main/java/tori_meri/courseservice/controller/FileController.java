package tori_meri.courseservice.controller;

import tori_meri.courseservice.dto.FileUploadResponse;
import tori_meri.courseservice.entity.Attachment;
import tori_meri.courseservice.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "File Management", description = "APIs for file upload and download")
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload/{lessonId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Upload file", description = "Upload a file for a lesson (Admin and Teacher only)")
    public ResponseEntity<FileUploadResponse> uploadFile(
            @PathVariable Long lessonId,
            @RequestParam("file") MultipartFile file) {

        String username = getCurrentUsername();
        log.info("POST /api/files/upload/{} - Uploading file by user: {}", lessonId, username);

        Attachment attachment = fileStorageService.uploadFile(file, lessonId, username);

        FileUploadResponse response = FileUploadResponse.builder()
                .fileName(attachment.getName())
                .fileUrl(attachment.getUrl())
                .fileSize(attachment.getFileSize())
                .contentType(attachment.getContentType())
                .attachmentId(attachment.getId())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/download/{fileKey}")
    @Operation(summary = "Download file", description = "Download a file by file key")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileKey) {
        log.info("GET /api/files/download/{} - Downloading file", fileKey);
        return fileStorageService.downloadFile(fileKey);
    }

    @DeleteMapping("/{fileKey}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete file", description = "Delete a file (Admin and Teacher only)")
    public ResponseEntity<Void> deleteFile(@PathVariable String fileKey) {
        String username = getCurrentUsername();
        log.info("DELETE /api/files/{} - Deleting file by user: {}", fileKey, username);
        fileStorageService.deleteFile(fileKey, username);
        return ResponseEntity.noContent().build();
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}