package tori_meri.courseservice.service;

import tori_meri.courseservice.dto.CourseDTO;
import tori_meri.courseservice.entity.Course;
import tori_meri.courseservice.mapper.CourseMapper;
import tori_meri.courseservice.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;

    public List<CourseDTO> findAll() {
        log.info("Finding all courses");
        List<CourseDTO> courses = courseRepository.findAll()
                .stream()
                .map(courseMapper::toDTO)
                .collect(Collectors.toList());
        log.info("Found {} courses", courses.size());
        return courses;
    }

    public CourseDTO findById(Long id) {
        log.info("Finding course by id: {}", id);
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Course not found with id: {}", id);
                    return new IllegalArgumentException("Course not found with id: " + id);
                });
        return courseMapper.toDTO(course);
    }

    @Transactional
    public CourseDTO create(CourseDTO courseDTO) {
        log.info("Creating new course");
        log.debug("Course data: {}", courseDTO);

        if (courseRepository.existsByTitle(courseDTO.getTitle())) {
            log.error("Course with title '{}' already exists", courseDTO.getTitle());
            throw new IllegalArgumentException("Course with title '" + courseDTO.getTitle() + "' already exists");
        }

        Course course = courseMapper.toEntityWithoutChapters(courseDTO);
        Course savedCourse = courseRepository.save(course);

        log.info("Course created successfully with id: {}", savedCourse.getId());
        return courseMapper.toDTO(savedCourse);
    }

    @Transactional
    public CourseDTO update(Long id, CourseDTO courseDTO) {
        log.info("Updating course with id: {}", id);

        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Course not found for update with id: {}", id);
                    return new IllegalArgumentException("Course not found with id: " + id);
                });

        // Check if title is being changed and if new title already exists
        if (!existingCourse.getTitle().equals(courseDTO.getTitle()) &&
                courseRepository.existsByTitle(courseDTO.getTitle())) {
            log.error("Course with title '{}' already exists", courseDTO.getTitle());
            throw new IllegalArgumentException("Course with title '" + courseDTO.getTitle() + "' already exists");
        }

        existingCourse.setTitle(courseDTO.getTitle());
        existingCourse.setDescription(courseDTO.getDescription());

        Course updatedCourse = courseRepository.save(existingCourse);
        log.info("Course updated successfully with id: {}", id);

        return courseMapper.toDTO(updatedCourse);
    }

    @Transactional
    public void delete(Long id) {
        log.info("Deleting course with id: {}", id);

        if (!courseRepository.existsById(id)) {
            log.error("Course not found for deletion with id: {}", id);
            throw new IllegalArgumentException("Course not found with id: " + id);
        }

        courseRepository.deleteById(id);
        log.info("Course deleted successfully with id: {}", id);
    }
}