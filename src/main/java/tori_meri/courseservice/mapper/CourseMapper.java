package tori_meri.courseservice.mapper;

import tori_meri.courseservice.dto.CourseDTO;
import tori_meri.courseservice.entity.Course;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", uses = ChapterMapper.class)
public interface CourseMapper {

    CourseMapper INSTANCE = Mappers.getMapper(CourseMapper.class);

    @Mapping(target = "chapters", source = "chapters")
    CourseDTO toDTO(Course course);

    @Mapping(target = "chapters", ignore = true)
    Course toEntity(CourseDTO courseDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "chapters", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Course toEntityWithoutChapters(CourseDTO courseDTO);
}