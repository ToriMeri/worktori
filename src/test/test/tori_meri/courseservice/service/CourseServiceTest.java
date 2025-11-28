package tori_meri.courseservice.service;

import tori_meri.courseservice.dto.CourseDTO;
import tori_meri.courseservice.entity.Course;
import tori_meri.courseservice.mapper.CourseMapper;
import tori_meri.courseservice.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CourseMapper courseMapper;

    @InjectMocks
    private CourseService courseService;

    @Test
    void findAll_ShouldReturnAllCourses() {
        // Given
        Course course1 = Course.builder().id(1L).title("Course 1").build();
        Course course2 = Course.builder().id(2L).title("Course 2").build();
        CourseDTO courseDTO1 = CourseDTO.builder().id(1L).title("Course 1").build();
        CourseDTO courseDTO2 = CourseDTO.builder().id(2L).title("Course 2").build();

        when(courseRepository.findAll()).thenReturn(Arrays.asList(course1, course2));
        when(courseMapper.toDTO(course1)).thenReturn(courseDTO1);
        when(courseMapper.toDTO(course2)).thenReturn(courseDTO2);

        // When
        List<CourseDTO> result = courseService.findAll();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Course 1", result.get(0).getTitle());
        assertEquals("Course 2", result.get(1).getTitle());
        verify(courseRepository, times(1)).findAll();
    }

    @Test
    void findById_WhenCourseExists_ShouldReturnCourse() {
        // Given
        Long courseId = 1L;
        Course course = Course.builder().id(courseId).title("Course 1").build();
        CourseDTO courseDTO = CourseDTO.builder().id(courseId).title("Course 1").build();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(courseMapper.toDTO(course)).thenReturn(courseDTO);

        // When
        CourseDTO result = courseService.findById(courseId);

        // Then
        assertNotNull(result);
        assertEquals(courseId, result.getId());
        assertEquals("Course 1", result.getTitle());
        verify(courseRepository, times(1)).findById(courseId);
    }

    @Test
    void findById_WhenCourseNotExists_ShouldThrowException() {
        // Given
        Long courseId = 1L;
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> courseService.findById(courseId));

        assertEquals("Course not found with id: " + courseId, exception.getMessage());
        verify(courseRepository, times(1)).findById(courseId);
    }

    @Test
    void create_ShouldSaveAndReturnCourse() {
        // Given
        CourseDTO inputDTO = CourseDTO.builder().title("New Course").description("Description").build();
        Course course = Course.builder().title("New Course").description("Description").build();
        Course savedCourse = Course.builder().id(1L).title("New Course").description("Description").build();
        CourseDTO expectedDTO = CourseDTO.builder().id(1L).title("New Course").description("Description").build();

        when(courseRepository.existsByTitle(inputDTO.getTitle())).thenReturn(false);
        when(courseMapper.toEntityWithoutChapters(inputDTO)).thenReturn(course);
        when(courseRepository.save(course)).thenReturn(savedCourse);
        when(courseMapper.toDTO(savedCourse)).thenReturn(expectedDTO);

        // When
        CourseDTO result = courseService.create(inputDTO);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("New Course", result.getTitle());
        verify(courseRepository, times(1)).existsByTitle("New Course");
        verify(courseRepository, times(1)).save(course);
    }

    @Test
    void create_WhenTitleExists_ShouldThrowException() {
        // Given
        CourseDTO inputDTO = CourseDTO.builder().title("Existing Course").build();
        when(courseRepository.existsByTitle(inputDTO.getTitle())).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> courseService.create(inputDTO));

        assertEquals("Course with title 'Existing Course' already exists", exception.getMessage());
        verify(courseRepository, times(1)).existsByTitle("Existing Course");
        verify(courseRepository, never()).save(any());
    }

    @Test
    void delete_WhenCourseExists_ShouldDeleteCourse() {
        // Given
        Long courseId = 1L;
        when(courseRepository.existsById(courseId)).thenReturn(true);
        doNothing().when(courseRepository).deleteById(courseId);

        // When
        courseService.delete(courseId);

        // Then
        verify(courseRepository, times(1)).existsById(courseId);
        verify(courseRepository, times(1)).deleteById(courseId);
    }

    @Test
    void delete_WhenCourseNotExists_ShouldThrowException() {
        // Given
        Long courseId = 1L;
        when(courseRepository.existsById(courseId)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> courseService.delete(courseId));

        assertEquals("Course not found with id: " + courseId, exception.getMessage());
        verify(courseRepository, times(1)).existsById(courseId);
        verify(courseRepository, never()).deleteById(courseId);
    }
}