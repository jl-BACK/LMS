package edu.unimag.Lms.service;

import edu.unimag.Lms.api.dtos.EnrollmentDtos;
import java.util.List;
import java.util.UUID;

public interface EnrollmentService {

    EnrollmentDtos.EnrollmentResponse create(EnrollmentDtos.EnrollmentCreateRequest request);
    EnrollmentDtos.EnrollmentResponse getById(UUID id);
    List<EnrollmentDtos.EnrollmentResponse> getAll();
    EnrollmentDtos.EnrollmentResponse update(UUID id, EnrollmentDtos.EnrollmentUpdateRequest request);
    void delete(UUID id);

    // desde findByStudentId
    List<EnrollmentDtos.EnrollmentResponse> getByStudentId(UUID studentId);

    // desde findByStatus
    List<EnrollmentDtos.EnrollmentResponse> getByStatus(String status);

    // desde findByStudentIdAndStatus
    List<EnrollmentDtos.EnrollmentResponse> getByStudentIdAndStatus(UUID studentId, String status);
}