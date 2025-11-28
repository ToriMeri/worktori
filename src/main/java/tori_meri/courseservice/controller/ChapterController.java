package tori_meri.courseservice.controller;

import tori_meri.courseservice.dto.ChapterDTO;
import tori_meri.courseservice.service.ChapterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/courses/{courseId}/chapters")
@RequiredArgsConstructor
@Tag(name = "Chapter Management", description = "APIs for managing chapters within courses")
public class ChapterController {

    private final ChapterService chapterService;

    @GetMapping
    @Operation(summary = "Get all chapters for a course", description = "Retrieve all chapters for a specific course")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved chapters"),
            @ApiResponse(responseCode = "404", description = "Course not found")
    })
    public ResponseEntity<List<ChapterDTO>> getAllChapters(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long courseId) {
        log.info("GET /api/courses/{}/chapters - Getting all chapters for course", courseId);
        List<ChapterDTO> chapters = chapterService.findAllByCourseId(courseId);
        return ResponseEntity.ok(chapters);
    }

    @GetMapping("/{chapterId}")
    @Operation(summary = "Get chapter by ID for a course", description = "Retrieve a specific chapter by its ID within a course")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chapter found"),
            @ApiResponse(responseCode = "404", description = "Chapter or course not found")
    })
    public ResponseEntity<ChapterDTO> getChapterById(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long courseId,
            @Parameter(description = "Chapter ID", example = "1")
            @PathVariable Long chapterId) {
        log.info("GET /api/courses/{}/chapters/{} - Getting chapter by ID", courseId, chapterId);
        ChapterDTO chapter = chapterService.findByIdAndCourseId(chapterId, courseId);
        return ResponseEntity.ok(chapter);
    }

    @PostMapping
    @Operation(summary = "Create a new chapter for a course", description = "Create a new chapter within a specific course")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Chapter created successfully"),
            @ApiResponse(responseCode = "404", description = "Course not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<ChapterDTO> createChapter(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long courseId,
            @Valid @RequestBody ChapterDTO chapterDTO) {
        log.info("POST /api/courses/{}/chapters - Creating new chapter", courseId);
        ChapterDTO createdChapter = chapterService.create(courseId, chapterDTO);
        return new ResponseEntity<>(createdChapter, HttpStatus.CREATED);
    }

    @PutMapping("/{chapterId}")
    @Operation(summary = "Update an existing chapter", description = "Update a chapter within a specific course")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chapter updated successfully"),
            @ApiResponse(responseCode = "404", description = "Chapter or course not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<ChapterDTO> updateChapter(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long courseId,
            @Parameter(description = "Chapter ID", example = "1")
            @PathVariable Long chapterId,
            @Valid @RequestBody ChapterDTO chapterDTO) {
        log.info("PUT /api/courses/{}/chapters/{} - Updating chapter", courseId, chapterId);
        ChapterDTO updatedChapter = chapterService.update(courseId, chapterId, chapterDTO);
        return ResponseEntity.ok(updatedChapter);
    }

    @DeleteMapping("/{chapterId}")
    @Operation(summary = "Delete a chapter", description = "Delete a chapter by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Chapter deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Chapter not found")
    })
    public ResponseEntity<Void> deleteChapter(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long courseId,
            @Parameter(description = "Chapter ID", example = "1")
            @PathVariable Long chapterId) {
        log.info("DELETE /api/courses/{}/chapters/{} - Deleting chapter", courseId, chapterId);
        chapterService.delete(courseId, chapterId);
        return ResponseEntity.noContent().build();
    }
}