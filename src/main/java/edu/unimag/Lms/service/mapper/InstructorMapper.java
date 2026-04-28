package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.InstructorDtos;
import edu.unimag.Lms.entities.Instructor;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {InstructorProfileMapper.class})
public interface InstructorMapper {

    InstructorDtos.InstructorResponse toResponse(Instructor instructor);

    @Mapping(target = "profile", source = "profile")
    InstructorDtos.InstructorWithProfileResponse toWithProfileResponse(Instructor instructor);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profile", ignore = true)
    @Mapping(target = "courses", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Instructor toEntity(InstructorDtos.InstructorCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profile", ignore = true)
    @Mapping(target = "courses", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(InstructorDtos.InstructorUpdateRequest request, @MappingTarget Instructor instructor);
}