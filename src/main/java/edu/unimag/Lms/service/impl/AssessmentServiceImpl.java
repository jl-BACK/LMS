package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.AssessmentDtos;
import edu.unimag.Lms.entities.Assessment;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Student;
import edu.unimag.Lms.repository.AssessmentRepository;
import edu.unimag.Lms.repository.CourseRepository;
import edu.unimag.Lms.repository.StudentRepository;
import edu.unimag.Lms.service.AssessmentService;
import edu.unimag.Lms.service.mapper.AssessmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final AssessmentMapper assessmentMapper;

    @Override
    public AssessmentDtos.AssessmentResponse create(AssessmentDtos.AssessmentCreateRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + request.studentId()));

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + request.courseId()));

        Assessment assessment = assessmentMapper.toEntity(request);
        assessment.setStudent(student);
        assessment.setCourse(course);
        assessment.setTakenAt(Instant.now());

        return assessmentMapper.toResponse(assessmentRepository.save(assessment));
    }

    @Override
    @Transactional(readOnly = true)
    public AssessmentDtos.AssessmentResponse getById(UUID id) {
        return assessmentRepository.findById(id)
                .map(assessmentMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Assessment not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentDtos.AssessmentResponse> getAll() {
        return assessmentRepository.findAll()
                .stream()
                .map(assessmentMapper::toResponse)
                .toList();
    }

    @Override
    public AssessmentDtos.AssessmentResponse update(UUID id, AssessmentDtos.AssessmentUpdateRequest request) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assessment not found with id: " + id));

        assessmentMapper.updateEntity(request, assessment);

        return assessmentMapper.toResponse(assessmentRepository.save(assessment));
    }

    @Override
    public void delete(UUID id) {
        if (!assessmentRepository.existsById(id)) {
            throw new RuntimeException("Assessment not found with id: " + id);
        }
        assessmentRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentDtos.AssessmentResponse> getByStudentId(UUID studentId) {
        return assessmentRepository.findByStudentId(studentId)
                .stream()
                .map(assessmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentDtos.AssessmentResponse> getByCourseId(UUID courseId) {
        return assessmentRepository.findByCourseId(courseId)
                .stream()
                .map(assessmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentDtos.AssessmentResponse> getByType(String type) {
        return assessmentRepository.findByType(type)
                .stream()
                .map(assessmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentDtos.AssessmentResponse> getHighScores() {
        return assessmentRepository.findHighScores()
                .stream()
                .map(assessmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentDtos.AssessmentResponse> getByStudentHighScore(UUID studentId) {
        return assessmentRepository.findByStudentHighScore(studentId)
                .stream()
                .map(assessmentMapper::toResponse)
                .toList();
    }
}