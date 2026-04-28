package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.AssessmentDtos;
import edu.unimag.Lms.entities.Assessment;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AssessmentMapper {

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.fullName")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseTitle", source = "course.title")
    AssessmentDtos.AssessmentResponse toResponse(Assessment assessment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "takenAt", ignore = true)
    Assessment toEntity(AssessmentDtos.AssessmentCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "takenAt", ignore = true)
    void updateEntity(AssessmentDtos.AssessmentUpdateRequest request, @MappingTarget Assessment assessment);
}