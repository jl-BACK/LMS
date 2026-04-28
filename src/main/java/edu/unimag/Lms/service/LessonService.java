package edu.unimag.Lms.service;

import edu.unimag.Lms.api.dtos.LessonDtos;
import java.util.List;
import java.util.UUID;

public interface LessonService {

    LessonDtos.LessonResponse create(LessonDtos.LessonCreateRequest request);
    LessonDtos.LessonResponse getById(UUID id);
    List<LessonDtos.LessonResponse> getAll();
    LessonDtos.LessonResponse update(UUID id, LessonDtos.LessonUpdateRequest request);
    void delete(UUID id);

    // desde findByCourseId
    List<LessonDtos.LessonResponse> getByCourseId(UUID courseId);

    // desde findByOrderIndexAndCourse
    LessonDtos.LessonResponse getByOrderIndexAndCourseId(Integer orderIndex, UUID courseId);

    // desde findByCourseOrderByOrderIndex
    List<LessonDtos.LessonResponse> getByCourseOrderByOrderIndex(UUID courseId);
}