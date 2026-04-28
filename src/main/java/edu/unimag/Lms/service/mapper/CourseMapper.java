package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.CourseDtos;
import edu.unimag.Lms.entities.Course;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {LessonMapper.class})
public interface CourseMapper {

    @Mapping(target = "instructorId", source = "instructor.id")
    @Mapping(target = "instructorName", source = "instructor.fullName")
    CourseDtos.CourseResponse toResponse(Course course);

    @Mapping(target = "instructorId", source = "instructor.id")
    @Mapping(target = "instructorName", source = "instructor.fullName")
    CourseDtos.CourseWithLessonsResponse toWithLessonsResponse(Course course);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "instructor", ignore = true)
    @Mapping(target = "lessons", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "assessments", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    Course toEntity(CourseDtos.CourseCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "instructor", ignore = true)
    @Mapping(target = "lessons", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "assessments", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(CourseDtos.CourseUpdateRequest request, @MappingTarget Course course);
}