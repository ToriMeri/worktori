package tori_meri.courseservice.repository;

import tori_meri.courseservice.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByChapterId(Long chapterId);
    Optional<Lesson> findByIdAndChapterId(Long id, Long chapterId);
    boolean existsByTitleAndChapterId(String title, Long chapterId);

    @Query("SELECT l FROM Lesson l JOIN l.chapter c JOIN c.course co WHERE l.id = :lessonId AND co.id = :courseId")
    Optional<Lesson> findByIdAndCourseId(@Param("lessonId") Long lessonId, @Param("courseId") Long courseId);
}