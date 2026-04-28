package edu.unimag.Lms.service;

import edu.unimag.Lms.api.dtos.InstructorDtos;
import java.util.List;
import java.util.UUID;

public interface InstructorService {

    InstructorDtos.InstructorResponse create(InstructorDtos.InstructorCreateRequest request);
    InstructorDtos.InstructorResponse getById(UUID id);
    List<InstructorDtos.InstructorResponse> getAll();
    InstructorDtos.InstructorResponse update(UUID id, InstructorDtos.InstructorUpdateRequest request);
    void delete(UUID id);

    // incluye el perfil del instructor
    InstructorDtos.InstructorWithProfileResponse getWithProfile(UUID id);

    // desde findInstructorsWithACourse
    List<InstructorDtos.InstructorResponse> getInstructorsWithACourse();
}