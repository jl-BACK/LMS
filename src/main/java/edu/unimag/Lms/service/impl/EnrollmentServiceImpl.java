package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.EnrollmentDtos;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Enrollment;
import edu.unimag.Lms.entities.Student;
import edu.unimag.Lms.repository.CourseRepository;
import edu.unimag.Lms.repository.EnrollmentRepository;
import edu.unimag.Lms.repository.StudentRepository;
import edu.unimag.Lms.service.EnrollmentService;
import edu.unimag.Lms.service.mapper.EnrollmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentMapper enrollmentMapper;

    @Override
    public EnrollmentDtos.EnrollmentResponse create(EnrollmentDtos.EnrollmentCreateRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + request.studentId()));

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + request.courseId()));

        Enrollment enrollment = enrollmentMapper.toEntity(request);
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrolledAt(Instant.now());

        return enrollmentMapper.toResponse(enrollmentRepository.save(enrollment));
    }

    @Override
    @Transactional(readOnly = true)
    public EnrollmentDtos.EnrollmentResponse getById(UUID id) {
        return enrollmentRepository.findById(id)
                .map(enrollmentMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Enrollment not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDtos.EnrollmentResponse> getAll() {
        return enrollmentRepository.findAll()
                .stream()
                .map(enrollmentMapper::toResponse)
                .toList();
    }

    @Override
    public EnrollmentDtos.EnrollmentResponse update(UUID id, EnrollmentDtos.EnrollmentUpdateRequest request) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enrollment not found with id: " + id));

        enrollmentMapper.updateEntity(request, enrollment);

        return enrollmentMapper.toResponse(enrollmentRepository.save(enrollment));
    }

    @Override
    public void delete(UUID id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new RuntimeException("Enrollment not found with id: " + id);
        }
        enrollmentRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDtos.EnrollmentResponse> getByStudentId(UUID studentId) {
        return enrollmentRepository.findByStudentId(studentId)
                .stream()
                .map(enrollmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDtos.EnrollmentResponse> getByStatus(String status) {
        return enrollmentRepository.findByStatus(status)
                .stream()
                .map(enrollmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDtos.EnrollmentResponse> getByStudentIdAndStatus(UUID studentId, String status) {
        return enrollmentRepository.findByStudentIdAndStatus(studentId, status)
                .stream()
                .map(enrollmentMapper::toResponse)
                .toList();
    }
}