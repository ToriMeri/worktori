package tori_meri.courseservice.service;

import tori_meri.courseservice.entity.Attachment;
import tori_meri.courseservice.entity.Lesson;
import tori_meri.courseservice.repository.AttachmentRepository;
import tori_meri.courseservice.repository.LessonRepository;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final MinioClient minioClient;
    private final AttachmentRepository attachmentRepository;
    private final LessonRepository lessonRepository;

    @Value("${minio.bucket-name}")
    private String bucketName;

    public Attachment uploadFile(MultipartFile file, Long lessonId, String uploadedBy) {
        log.info("Uploading file '{}' for lesson id: {} by user: {}", file.getOriginalFilename(), lessonId, uploadedBy);

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found with id: " + lessonId));

        try {
            String fileName = file.getOriginalFilename();
            String fileKey = generateFileKey(fileName);

            // Upload to MinIO
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileKey)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            String fileUrl = String.format("/api/files/download/%s", fileKey);

            // Save attachment metadata
            Attachment attachment = Attachment.builder()
                    .name(fileName)
                    .url(fileUrl)
                    .fileKey(fileKey)
                    .fileSize(file.getSize())
                    .contentType(file.getContentType())
                    .lesson(lesson)
                    .build();

            Attachment savedAttachment = attachmentRepository.save(attachment);

            log.info("File uploaded successfully: {}", fileKey);
            return savedAttachment;

        } catch (Exception e) {
            log.error("Failed to upload file: {}", e.getMessage());
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }
    }

    public ResponseEntity<Resource> downloadFile(String fileKey) {
        log.info("Downloading file with key: {}", fileKey);

        Attachment attachment = attachmentRepository.findByFileKey(fileKey)
                .orElseThrow(() -> new IllegalArgumentException("File not found with key: " + fileKey));

        try {
            InputStream stream = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileKey)
                            .build()
            );

            Resource resource = new InputStreamResource(stream);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(attachment.getContentType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + attachment.getName() + "\"")
                    .body(resource);

        } catch (Exception e) {
            log.error("Failed to download file: {}", e.getMessage());
            throw new RuntimeException("Failed to download file: " + e.getMessage());
        }
    }

    public void deleteFile(String fileKey, String deletedBy) {
        log.info("Deleting file with key: {} by user: {}", fileKey, deletedBy);

        Attachment attachment = attachmentRepository.findByFileKey(fileKey)
                .orElseThrow(() -> new IllegalArgumentException("File not found with key: " + fileKey));

        try {
            // Delete from MinIO
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileKey)
                            .build()
            );

            // Delete from database
            attachmentRepository.delete(attachment);

            log.info("File deleted successfully: {}", fileKey);

        } catch (Exception e) {
            log.error("Failed to delete file: {}", e.getMessage());
            throw new RuntimeException("Failed to delete file: " + e.getMessage());
        }
    }

    public boolean hasAccessToLessonFile(String fileKey, Long courseId) {
        log.debug("Checking access to file {} for course {}", fileKey, courseId);

        return attachmentRepository.findByIdAndCourseId(
                attachmentRepository.findByFileKey(fileKey)
                        .orElseThrow(() -> new IllegalArgumentException("File not found"))
                        .getId(),
                courseId
        ).isPresent();
    }

    private String generateFileKey(String fileName) {
        String uuid = UUID.randomUUID().toString();
        String extension = "";

        if (fileName != null && fileName.contains(".")) {
            extension = fileName.substring(fileName.lastIndexOf("."));
        }

        return uuid + extension;
    }
}