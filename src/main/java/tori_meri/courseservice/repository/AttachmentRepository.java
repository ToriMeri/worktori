package tori_meri.courseservice.repository;

import tori_meri.courseservice.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByLessonId(Long lessonId);

    @Query("SELECT a FROM Attachment a JOIN a.lesson l JOIN l.chapter c JOIN c.course co WHERE a.id = :attachmentId AND co.id = :courseId")
    Optional<Attachment> findByIdAndCourseId(@Param("attachmentId") Long attachmentId, @Param("courseId") Long courseId);

    Optional<Attachment> findByFileKey(String fileKey);
}