package tori_meri.courseservice.controller;

import tori_meri.courseservice.dto.ChapterDTO;
import tori_meri.courseservice.service.ChapterService;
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
@RequestMapping("/api/chapter")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Chapter Admin Management", description = "APIs for managing chapters (Admin only)")
public class ChapterAdminController {

    private final ChapterService chapterService;

    @PostMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create chapter", description = "Create a new chapter for a course (Admin only)")
    public ResponseEntity<ChapterDTO> createChapter(
            @PathVariable Long courseId,
            @Valid @RequestBody ChapterDTO chapterDTO) {
        log.info("POST /api/chapter/{} - Creating new chapter by admin", courseId);
        ChapterDTO createdChapter = chapterService.create(courseId, chapterDTO);
        return new ResponseEntity<>(createdChapter, HttpStatus.CREATED);
    }

    @PutMapping("/{courseId}/{chapterId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update chapter", description = "Update an existing chapter (Admin only)")
    public ResponseEntity<ChapterDTO> updateChapter(
            @PathVariable Long courseId,
            @PathVariable Long chapterId,
            @Valid @RequestBody ChapterDTO chapterDTO) {
        log.info("PUT /api/chapter/{}/{} - Updating chapter by admin", courseId, chapterId);
        ChapterDTO updatedChapter = chapterService.update(courseId, chapterId, chapterDTO);
        return ResponseEntity.ok(updatedChapter);
    }

    @DeleteMapping("/{courseId}/{chapterId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete chapter", description = "Delete a chapter (Admin only)")
    public ResponseEntity<Void> deleteChapter(
            @PathVariable Long courseId,
            @PathVariable Long chapterId) {
        log.info("DELETE /api/chapter/{}/{} - Deleting chapter by admin", courseId, chapterId);
        chapterService.delete(courseId, chapterId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all chapters for course", description = "Get all chapters for a course (Admin only)")
    public ResponseEntity<List<ChapterDTO>> getAllChapters(@PathVariable Long courseId) {
        log.info("GET /api/chapter/course/{} - Getting all chapters by admin", courseId);
        List<ChapterDTO> chapters = chapterService.findAllByCourseId(courseId);
        return ResponseEntity.ok(chapters);
    }
}