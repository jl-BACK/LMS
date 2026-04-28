package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.LessonDtos;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Lesson;
import edu.unimag.Lms.repository.CourseRepository;
import edu.unimag.Lms.repository.LessonRepository;
import edu.unimag.Lms.service.LessonService;
import edu.unimag.Lms.service.mapper.LessonMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final LessonMapper lessonMapper;

    @Override
    public LessonDtos.LessonResponse create(LessonDtos.LessonCreateRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + request.courseId()));

        Lesson lesson = lessonMapper.toEntity(request);
        lesson.setCourse(course);

        return lessonMapper.toResponse(lessonRepository.save(lesson));
    }

    @Override
    @Transactional(readOnly = true)
    public LessonDtos.LessonResponse getById(UUID id) {
        return lessonRepository.findById(id)
                .map(lessonMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonDtos.LessonResponse> getAll() {
        return lessonRepository.findAll()
                .stream()
                .map(lessonMapper::toResponse)
                .toList();
    }

    @Override
    public LessonDtos.LessonResponse update(UUID id, LessonDtos.LessonUpdateRequest request) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + id));

        lessonMapper.updateEntity(request, lesson);

        return lessonMapper.toResponse(lessonRepository.save(lesson));
    }

    @Override
    public void delete(UUID id) {
        if (!lessonRepository.existsById(id)) {
            throw new RuntimeException("Lesson not found with id: " + id);
        }
        lessonRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonDtos.LessonResponse> getByCourseId(UUID courseId) {
        return lessonRepository.findByCourseId(courseId)
                .stream()
                .map(lessonMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LessonDtos.LessonResponse getByOrderIndexAndCourseId(Integer orderIndex, UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        return lessonRepository.findByOrderIndexAndCourse(orderIndex, course)
                .map(lessonMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Lesson not found with orderIndex: " + orderIndex));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonDtos.LessonResponse> getByCourseOrderByOrderIndex(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        return lessonRepository.findByCourseOrderByOrderIndex(course)
                .stream()
                .map(lessonMapper::toResponse)
                .toList();
    }
}