package tori_meri.courseservice.controller;

import tori_meri.courseservice.dto.CourseDTO;
import tori_meri.courseservice.service.CourseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CourseService courseService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllCourses_ShouldReturnCourses() throws Exception {
        // Given
        CourseDTO course1 = CourseDTO.builder().id(1L).title("Course 1").build();
        CourseDTO course2 = CourseDTO.builder().id(2L).title("Course 2").build();

        when(courseService.findAll()).thenReturn(Arrays.asList(course1, course2));

        // When & Then
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Course 1"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Course 2"));

        verify(courseService, times(1)).findAll();
    }

    @Test
    void getCourseById_WhenExists_ShouldReturnCourse() throws Exception {
        // Given
        Long courseId = 1L;
        CourseDTO course = CourseDTO.builder().id(courseId).title("Course 1").build();

        when(courseService.findById(courseId)).thenReturn(course);

        // When & Then
        mockMvc.perform(get("/api/courses/{id}", courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(courseId))
                .andExpect(jsonPath("$.title").value("Course 1"));

        verify(courseService, times(1)).findById(courseId);
    }

    @Test
    void createCourse_ShouldReturnCreated() throws Exception {
        // Given
        CourseDTO inputDTO = CourseDTO.builder().title("New Course").description("Description").build();
        CourseDTO createdDTO = CourseDTO.builder().id(1L).title("New Course").description("Description").build();

        when(courseService.create(any(CourseDTO.class))).thenReturn(createdDTO);

        // When & Then
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("New Course"))
                .andExpect(jsonPath("$.description").value("Description"));

        verify(courseService, times(1)).create(any(CourseDTO.class));
    }

    @Test
    void createCourse_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given
        CourseDTO invalidDTO = CourseDTO.builder().title("").build(); // Empty title

        // When & Then
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());

        verify(courseService, never()).create(any());
    }

    @Test
    void updateCourse_ShouldReturnUpdatedCourse() throws Exception {
        // Given
        Long courseId = 1L;
        CourseDTO inputDTO = CourseDTO.builder().title("Updated Course").description("Updated Description").build();
        CourseDTO updatedDTO = CourseDTO.builder().id(courseId).title("Updated Course").description("Updated Description").build();

        when(courseService.update(eq(courseId), any(CourseDTO.class))).thenReturn(updatedDTO);

        // When & Then
        mockMvc.perform(put("/api/courses/{id}", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(courseId))
                .andExpect(jsonPath("$.title").value("Updated Course"))
                .andExpect(jsonPath("$.description").value("Updated Description"));

        verify(courseService, times(1)).update(eq(courseId), any(CourseDTO.class));
    }

    @Test
    void deleteCourse_ShouldReturnNoContent() throws Exception {
        // Given
        Long courseId = 1L;
        doNothing().when(courseService).delete(courseId);

        // When & Then
        mockMvc.perform(delete("/api/courses/{id}", courseId))
                .andExpect(status().isNoContent());

        verify(courseService, times(1)).delete(courseId);
    }
}