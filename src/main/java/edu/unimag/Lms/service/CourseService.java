package edu.unimag.Lms.service;

import edu.unimag.Lms.api.dtos.CourseDtos;
import java.util.List;
import java.util.UUID;

public interface CourseService {

    CourseDtos.CourseResponse create(CourseDtos.CourseCreateRequest request);
    CourseDtos.CourseResponse getById(UUID id);
    List<CourseDtos.CourseResponse> getAll();
    CourseDtos.CourseResponse update(UUID id, CourseDtos.CourseUpdateRequest request);
    void delete(UUID id);

    // desde findByInstructorId
    List<CourseDtos.CourseResponse> getByInstructorId(UUID instructorId);

    // desde findByInstructorIdAndActive
    List<CourseDtos.CourseResponse> getByInstructorIdAndActive(UUID instructorId, boolean active);

    // desde findByInstructorIdAndStatus
    List<CourseDtos.CourseResponse> getByInstructorIdAndStatus(UUID instructorId, String status);

    // desde findByActive
    List<CourseDtos.CourseResponse> getByActive(boolean active);

    // desde findCourseWithLessons
    CourseDtos.CourseWithLessonsResponse getCourseWithLessons(UUID courseId);
}