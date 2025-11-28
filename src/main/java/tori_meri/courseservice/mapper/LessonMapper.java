package tori_meri.courseservice.mapper;

import tori_meri.courseservice.dto.LessonDTO;
import tori_meri.courseservice.entity.Lesson;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = AttachmentMapper.class)
public interface LessonMapper {

    @Mapping(source = "chapter.id", target = "chapterId")
    @Mapping(source = "attachments", target = "attachments")
    LessonDTO toDTO(Lesson lesson);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "chapter", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Lesson toEntity(LessonDTO lessonDTO);
}