package tori_meri.courseservice.repository;

import tori_meri.courseservice.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findByCourseId(Long courseId);
    Optional<Chapter> findByIdAndCourseId(Long id, Long courseId);
    boolean existsByTitleAndCourseId(String title, Long courseId);

    @Query("SELECT COUNT(c) FROM Chapter c WHERE c.course.id = :courseId")
    long countByCourseId(@Param("courseId") Long courseId);
}