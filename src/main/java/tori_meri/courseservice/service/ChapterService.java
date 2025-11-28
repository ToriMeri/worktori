package tori_meri.courseservice.service;

import tori_meri.courseservice.dto.ChapterDTO;
import tori_meri.courseservice.entity.Chapter;
import tori_meri.courseservice.entity.Course;
import tori_meri.courseservice.mapper.ChapterMapper;
import tori_meri.courseservice.repository.ChapterRepository;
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
public class ChapterService {

    private final ChapterRepository chapterRepository;
    private final CourseRepository courseRepository;
    private final ChapterMapper chapterMapper;

    public List<ChapterDTO> findAllByCourseId(Long courseId) {
        log.info("Finding all chapters for course id: {}", courseId);
        validateCourseExists(courseId);

        List<ChapterDTO> chapters = chapterRepository.findByCourseId(courseId)
                .stream()
                .map(chapterMapper::toDTO)
                .collect(Collectors.toList());

        log.info("Found {} chapters for course id: {}", chapters.size(), courseId);
        return chapters;
    }

    public ChapterDTO findByIdAndCourseId(Long id, Long courseId) {
        log.info("Finding chapter by id: {} for course id: {}", id, courseId);

        Chapter chapter = chapterRepository.findByIdAndCourseId(id, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found with id: {} for course id: {}", id, courseId);
                    return new IllegalArgumentException("Chapter not found with id: " + id + " for course id: " + courseId);
                });

        return chapterMapper.toDTO(chapter);
    }

    @Transactional
    public ChapterDTO create(Long courseId, ChapterDTO chapterDTO) {
        log.info("Creating new chapter for course id: {}", courseId);
        log.debug("Chapter data: {}", chapterDTO);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.error("Course not found for chapter creation with id: {}", courseId);
                    return new IllegalArgumentException("Course not found with id: " + courseId);
                });

        if (chapterRepository.existsByTitleAndCourseId(chapterDTO.getTitle(), courseId)) {
            log.error("Chapter with title '{}' already exists in course id: {}", chapterDTO.getTitle(), courseId);
            throw new IllegalArgumentException("Chapter with title '" + chapterDTO.getTitle() + "' already exists in this course");
        }

        Chapter chapter = chapterMapper.toEntity(chapterDTO);
        chapter.setCourse(course);

        Chapter savedChapter = chapterRepository.save(chapter);
        log.info("Chapter created successfully with id: {}", savedChapter.getId());

        return chapterMapper.toDTO(savedChapter);
    }

    @Transactional
    public ChapterDTO update(Long courseId, Long chapterId, ChapterDTO chapterDTO) {
        log.info("Updating chapter with id: {} for course id: {}", chapterId, courseId);

        Chapter existingChapter = chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> {
                    log.error("Chapter not found for update with id: {} for course id: {}", chapterId, courseId);
                    return new IllegalArgumentException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
                });

        // Check if title is being changed and if new title already exists in the same course
        if (!existingChapter.getTitle().equals(chapterDTO.getTitle()) &&
                chapterRepository.existsByTitleAndCourseId(chapterDTO.getTitle(), courseId)) {
            log.error("Chapter with title '{}' already exists in course id: {}", chapterDTO.getTitle(), courseId);
            throw new IllegalArgumentException("Chapter with title '" + chapterDTO.getTitle() + "' already exists in this course");
        }

        existingChapter.setTitle(chapterDTO.getTitle());
        existingChapter.setContent(chapterDTO.getContent());
        existingChapter.setOrderIndex(chapterDTO.getOrderIndex());

        Chapter updatedChapter = chapterRepository.save(existingChapter);
        log.info("Chapter updated successfully with id: {}", chapterId);

        return chapterMapper.toDTO(updatedChapter);
    }

    @Transactional
    public void delete(Long courseId, Long chapterId) {
        log.info("Deleting chapter with id: {} for course id: {}", chapterId, courseId);

        if (!chapterRepository.existsById(chapterId)) {
            log.error("Chapter not found for deletion with id: {} for course id: {}", chapterId, courseId);
            throw new IllegalArgumentException("Chapter not found with id: " + chapterId + " for course id: " + courseId);
        }

        chapterRepository.deleteById(chapterId);
        log.info("Chapter deleted successfully with id: {}", chapterId);
    }

    private void validateCourseExists(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            log.error("Course not found with id: {}", courseId);
            throw new IllegalArgumentException("Course not found with id: " + courseId);
        }
    }
}