package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.EnrollmentDtos;
import edu.unimag.Lms.entities.Enrollment;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface EnrollmentMapper {

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.fullName")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseTitle", source = "course.title")
    EnrollmentDtos.EnrollmentResponse toResponse(Enrollment enrollment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "enrolledAt", ignore = true)
    Enrollment toEntity(EnrollmentDtos.EnrollmentCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "enrolledAt", ignore = true)
    void updateEntity(EnrollmentDtos.EnrollmentUpdateRequest request, @MappingTarget Enrollment enrollment);
}