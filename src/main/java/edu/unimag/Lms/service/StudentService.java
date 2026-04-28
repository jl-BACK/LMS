package edu.unimag.Lms.service;

import edu.unimag.Lms.api.dtos.StudentDtos;
import java.util.List;
import java.util.UUID;

public interface StudentService {

    StudentDtos.StudentResponse create(StudentDtos.StudentCreateRequest request);
    StudentDtos.StudentResponse getById(UUID id);
    List<StudentDtos.StudentResponse> getAll();
    StudentDtos.StudentResponse update(UUID id, StudentDtos.StudentUpdateRequest request);
    void delete(UUID id);

    // desde findByFullName
    StudentDtos.StudentResponse getByFullName(String fullName);

    // desde findByCourseId
    List<StudentDtos.StudentResponse> getByCourseId(UUID courseId);
}