package edu.unimag.Lms.service;

import edu.unimag.Lms.api.dtos.InstructorProfileDtos;
import java.util.List;
import java.util.UUID;

public interface InstructorProfileService {

    InstructorProfileDtos.InstructorProfileResponse create(InstructorProfileDtos.InstructorProfileCreateRequest request);
    InstructorProfileDtos.InstructorProfileResponse getById(UUID id);
    List<InstructorProfileDtos.InstructorProfileResponse> getAll();
    InstructorProfileDtos.InstructorProfileResponse update(UUID id, InstructorProfileDtos.InstructorProfileUpdateRequest request);
    void delete(UUID id);

    // desde findByInstructorId
    InstructorProfileDtos.InstructorProfileResponse getByInstructorId(UUID instructorId);
}