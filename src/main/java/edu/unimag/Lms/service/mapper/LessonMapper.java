package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.LessonDtos;
import edu.unimag.Lms.entities.Lesson;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface LessonMapper {

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseTitle", source = "course.title")
    LessonDtos.LessonResponse toResponse(Lesson lesson);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    Lesson toEntity(LessonDtos.LessonCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    void updateEntity(LessonDtos.LessonUpdateRequest request, @MappingTarget Lesson lesson);
}