package tori_meri.courseservice.mapper;

import tori_meri.courseservice.dto.AttachmentDTO;
import tori_meri.courseservice.entity.Attachment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {

    @Mapping(source = "lesson.id", target = "lessonId")
    AttachmentDTO toDTO(Attachment attachment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lesson", ignore = true)
    @Mapping(target = "createdTime", ignore = true)
    Attachment toEntity(AttachmentDTO attachmentDTO);
}