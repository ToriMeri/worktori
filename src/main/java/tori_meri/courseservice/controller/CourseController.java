package tori_meri.courseservice.controller;

import tori_meri.courseservice.dto.CourseDTO;
import tori_meri.courseservice.service.CourseService;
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
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Tag(name = "Course Management", description = "APIs for managing courses")
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    @Operation(summary = "Get all courses", description = "Retrieve a list of all available courses")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved courses")
    public ResponseEntity<List<CourseDTO>> getAllCourses() {
        log.info("GET /api/courses - Getting all courses");
        List<CourseDTO> courses = courseService.findAll();
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get course by ID", description = "Retrieve a specific course by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Course found"),
            @ApiResponse(responseCode = "404", description = "Course not found")
    })
    public ResponseEntity<CourseDTO> getCourseById(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long id) {
        log.info("GET /api/courses/{} - Getting course by ID", id);
        CourseDTO course = courseService.findById(id);
        return ResponseEntity.ok(course);
    }

    @PostMapping
    @Operation(summary = "Create a new course", description = "Create a new course with the provided data")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Course created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<CourseDTO> createCourse(
            @Valid @RequestBody CourseDTO courseDTO) {
        log.info("POST /api/courses - Creating new course");
        CourseDTO createdCourse = courseService.create(courseDTO);
        return new ResponseEntity<>(createdCourse, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing course", description = "Update a course with the provided data")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Course updated successfully"),
            @ApiResponse(responseCode = "404", description = "Course not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<CourseDTO> updateCourse(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CourseDTO courseDTO) {
        log.info("PUT /api/courses/{} - Updating course", id);
        CourseDTO updatedCourse = courseService.update(id, courseDTO);
        return ResponseEntity.ok(updatedCourse);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a course", description = "Delete a course by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Course deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Course not found")
    })
    public ResponseEntity<Void> deleteCourse(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable Long id) {
        log.info("DELETE /api/courses/{} - Deleting course", id);
        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}