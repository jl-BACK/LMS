package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.InstructorProfileDtos;
import edu.unimag.Lms.entities.InstructorProfile;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface InstructorProfileMapper {

    @Mapping(target = "instructorId", source = "instructor.id")
    InstructorProfileDtos.InstructorProfileResponse toResponse(InstructorProfile profile);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "instructor", ignore = true)
    InstructorProfile toEntity(InstructorProfileDtos.InstructorProfileCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "instructor", ignore = true)
    void updateEntity(InstructorProfileDtos.InstructorProfileUpdateRequest request, @MappingTarget InstructorProfile profile);
}