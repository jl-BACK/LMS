package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.CourseDtos;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.repository.CourseRepository;
import edu.unimag.Lms.repository.InstructorRepository;
import edu.unimag.Lms.service.CourseService;
import edu.unimag.Lms.service.mapper.CourseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final CourseMapper courseMapper;

    @Override
    public CourseDtos.CourseResponse create(CourseDtos.CourseCreateRequest request) {
        Instructor instructor = instructorRepository.findById(request.instructorId())
                .orElseThrow(() -> new RuntimeException("Instructor not found with id: " + request.instructorId()));

        Course course = courseMapper.toEntity(request);
        course.setInstructor(instructor);
        course.setActive(true);
        course.setCreatedAt(Instant.now());
        course.setUpdatedAt(Instant.now());

        return courseMapper.toResponse(courseRepository.save(course));
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDtos.CourseResponse getById(UUID id) {
        return courseRepository.findById(id)
                .map(courseMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDtos.CourseResponse> getAll() {
        return courseRepository.findAll()
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Override
    public CourseDtos.CourseResponse update(UUID id, CourseDtos.CourseUpdateRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));

        courseMapper.updateEntity(request, course);
        course.setUpdatedAt(Instant.now());

        return courseMapper.toResponse(courseRepository.save(course));
    }

    @Override
    public void delete(UUID id) {
        if (!courseRepository.existsById(id)) {
            throw new RuntimeException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDtos.CourseResponse> getByInstructorId(UUID instructorId) {
        return courseRepository.findByInstructorId(instructorId)
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDtos.CourseResponse> getByInstructorIdAndActive(UUID instructorId, boolean active) {
        return courseRepository.findByInstructorIdAndActive(instructorId, active)
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDtos.CourseResponse> getByInstructorIdAndStatus(UUID instructorId, String status) {
        return courseRepository.findByInstructorIdAndStatus(instructorId, status)
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDtos.CourseResponse> getByActive(boolean active) {
        return courseRepository.findByActive(active)
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDtos.CourseWithLessonsResponse getCourseWithLessons(UUID courseId) {
        return courseRepository.findCourseWithLessons(courseId)
                .map(courseMapper::toWithLessonsResponse)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
    }
}