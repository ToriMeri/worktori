package tori_meri.courseservice.service;

import tori_meri.courseservice.dto.LessonDTO;
import tori_meri.courseservice.entity.Chapter;
import tori_meri.courseservice.entity.Lesson;
import tori_meri.courseservice.mapper.LessonMapper;
import tori_meri.courseservice.repository.ChapterRepository;
import tori_meri.courseservice.repository.LessonRepository;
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
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ChapterRepository chapterRepository;
    private final LessonMapper lessonMapper;

    public List<LessonDTO> findAllByChapterId(Long chapterId) {
        log.info("Finding all lessons for chapter id: {}", chapterId);
        validateChapterExists(chapterId);

        return lessonRepository.findByChapterId(chapterId)
                .stream()
                .map(lessonMapper::toDTO)
                .collect(Collectors.toList());
    }

    public LessonDTO findByIdAndChapterId(Long id, Long chapterId) {
        log.info("Finding lesson by id: {} for chapter id: {}", id, chapterId);

        Lesson lesson = lessonRepository.findByIdAndChapterId(id, chapterId)
                .orElseThrow(() -> {
                    log.error("Lesson not found with id: {} for chapter id: {}", id, chapterId);
                    return new IllegalArgumentException("Lesson not found with id: " + id + " for chapter id: " + chapterId);
                });

        return lessonMapper.toDTO(lesson);
    }

    public LessonDTO findByIdAndCourseId(Long lessonId, Long courseId) {
        log.info("Finding lesson by id: {} for course id: {}", lessonId, courseId);

        Lesson lesson = lessonRepository.findByIdAndCourseId(lessonId, courseId)
                .orElseThrow(() -> {
                    log.error("Lesson not found with id: {} for course id: {}", lessonId, courseId);
                    return new IllegalArgumentException("Lesson not found with id: " + lessonId + " for course id: " + courseId);
                });

        return lessonMapper.toDTO(lesson);
    }

    @Transactional
    public LessonDTO create(Long chapterId, LessonDTO lessonDTO) {
        log.info("Creating new lesson for chapter id: {}", chapterId);
        log.debug("Lesson data: {}", lessonDTO);

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> {
                    log.error("Chapter not found for lesson creation with id: {}", chapterId);
                    return new IllegalArgumentException("Chapter not found with id: " + chapterId);
                });

        if (lessonRepository.existsByTitleAndChapterId(lessonDTO.getTitle(), chapterId)) {
            log.error("Lesson with title '{}' already exists in chapter id: {}", lessonDTO.getTitle(), chapterId);
            throw new IllegalArgumentException("Lesson with title '" + lessonDTO.getTitle() + "' already exists in this chapter");
        }

        Lesson lesson = lessonMapper.toEntity(lessonDTO);
        lesson.setChapter(chapter);

        Lesson savedLesson = lessonRepository.save(lesson);
        log.info("Lesson created successfully with id: {}", savedLesson.getId());

        return lessonMapper.toDTO(savedLesson);
    }

    @Transactional
    public LessonDTO update(Long chapterId, Long lessonId, LessonDTO lessonDTO) {
        log.info("Updating lesson with id: {} for chapter id: {}", lessonId, chapterId);

        Lesson existingLesson = lessonRepository.findByIdAndChapterId(lessonId, chapterId)
                .orElseThrow(() -> {
                    log.error("Lesson not found for update with id: {} for chapter id: {}", lessonId, chapterId);
                    return new IllegalArgumentException("Lesson not found with id: " + lessonId + " for chapter id: " + chapterId);
                });

        if (!existingLesson.getTitle().equals(lessonDTO.getTitle()) &&
                lessonRepository.existsByTitleAndChapterId(lessonDTO.getTitle(), chapterId)) {
            log.error("Lesson with title '{}' already exists in chapter id: {}", lessonDTO.getTitle(), chapterId);
            throw new IllegalArgumentException("Lesson with title '" + lessonDTO.getTitle() + "' already exists in this chapter");
        }

        existingLesson.setTitle(lessonDTO.getTitle());
        existingLesson.setContent(lessonDTO.getContent());
        existingLesson.setOrderIndex(lessonDTO.getOrderIndex());

        Lesson updatedLesson = lessonRepository.save(existingLesson);
        log.info("Lesson updated successfully with id: {}", lessonId);

        return lessonMapper.toDTO(updatedLesson);
    }

    @Transactional
    public void delete(Long chapterId, Long lessonId) {
        log.info("Deleting lesson with id: {} for chapter id: {}", lessonId, chapterId);

        if (!lessonRepository.existsById(lessonId)) {
            log.error("Lesson not found for deletion with id: {} for chapter id: {}", lessonId, chapterId);
            throw new IllegalArgumentException("Lesson not found with id: " + lessonId + " for chapter id: " + chapterId);
        }

        lessonRepository.deleteById(lessonId);
        log.info("Lesson deleted successfully with id: {}", lessonId);
    }

    private void validateChapterExists(Long chapterId) {
        if (!chapterRepository.existsById(chapterId)) {
            log.error("Chapter not found with id: {}", chapterId);
            throw new IllegalArgumentException("Chapter not found with id: " + chapterId);
        }
    }
}