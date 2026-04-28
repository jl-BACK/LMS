package edu.unimag.Lms.service;

import edu.unimag.Lms.api.dtos.AssessmentDtos;
import java.util.List;
import java.util.UUID;

public interface AssessmentService {

    AssessmentDtos.AssessmentResponse create(AssessmentDtos.AssessmentCreateRequest request);
    AssessmentDtos.AssessmentResponse getById(UUID id);
    List<AssessmentDtos.AssessmentResponse> getAll();
    AssessmentDtos.AssessmentResponse update(UUID id, AssessmentDtos.AssessmentUpdateRequest request);
    void delete(UUID id);

    List<AssessmentDtos.AssessmentResponse> getByStudentId(UUID studentId);
    List<AssessmentDtos.AssessmentResponse> getByCourseId(UUID courseId);
    List<AssessmentDtos.AssessmentResponse> getByType(String type);
    List<AssessmentDtos.AssessmentResponse> getHighScores();
    List<AssessmentDtos.AssessmentResponse> getByStudentHighScore(UUID studentId);
}