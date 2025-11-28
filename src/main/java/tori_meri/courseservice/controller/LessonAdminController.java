package tori_meri.courseservice.controller;

import tori_meri.courseservice.dto.LessonDTO;
import tori_meri.courseservice.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/lesson")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Lesson Admin Management", description = "APIs for managing lessons (Admin only)")
public class LessonAdminController {

    private final LessonService lessonService;

    @PostMapping("/{chapterId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create lesson", description = "Create a new lesson for a chapter (Admin only)")
    public ResponseEntity<LessonDTO> createLesson(
            @PathVariable Long chapterId,
            @Valid @RequestBody LessonDTO lessonDTO) {
        log.info("POST /api/lesson/{} - Creating new lesson by admin", chapterId);
        LessonDTO createdLesson = lessonService.create(chapterId, lessonDTO);
        return new ResponseEntity<>(createdLesson, HttpStatus.CREATED);
    }

    @PutMapping("/{chapterId}/{lessonId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update lesson", description = "Update an existing lesson (Admin only)")
    public ResponseEntity<LessonDTO> updateLesson(
            @PathVariable Long chapterId,
            @PathVariable Long lessonId,
            @Valid @RequestBody LessonDTO lessonDTO) {
        log.info("PUT /api/lesson/{}/{} - Updating lesson by admin", chapterId, lessonId);
        LessonDTO updatedLesson = lessonService.update(chapterId, lessonId, lessonDTO);
        return ResponseEntity.ok(updatedLesson);
    }

    @DeleteMapping("/{chapterId}/{lessonId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete lesson", description = "Delete a lesson (Admin only)")
    public ResponseEntity<Void> deleteLesson(
            @PathVariable Long chapterId,
            @PathVariable Long lessonId) {
        log.info("DELETE /api/lesson/{}/{} - Deleting lesson by admin", chapterId, lessonId);
        lessonService.delete(chapterId, lessonId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/chapter/{chapterId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all lessons for chapter", description = "Get all lessons for a chapter (Admin only)")
    public ResponseEntity<List<LessonDTO>> getAllLessons(@PathVariable Long chapterId) {
        log.info("GET /api/lesson/chapter/{} - Getting all lessons by admin", chapterId);
        List<LessonDTO> lessons = lessonService.findAllByChapterId(chapterId);
        return ResponseEntity.ok(lessons);
    }
}