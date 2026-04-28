package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.EnrollmentDtos;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Enrollment;
import edu.unimag.Lms.entities.Student;
import edu.unimag.Lms.repository.CourseRepository;
import edu.unimag.Lms.repository.EnrollmentRepository;
import edu.unimag.Lms.repository.StudentRepository;
import edu.unimag.Lms.service.mapper.EnrollmentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private EnrollmentMapper enrollmentMapper;

    @InjectMocks
    private EnrollmentServiceImpl enrollmentService;

    // ─── create ───────────────────────────────────────────────────────────────

    @Test
    void create_shouldSaveAndReturnResponse() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        EnrollmentDtos.EnrollmentCreateRequest request = new EnrollmentDtos.EnrollmentCreateRequest(
                studentId, courseId, "ACTIVE"
        );

        Student student = Student.builder().id(studentId).fullName("John Doe").build();
        Course course = Course.builder().id(courseId).title("Spring Boot").build();
        Enrollment enrollment = Enrollment.builder().status("ACTIVE").build();
        Enrollment saved = Enrollment.builder().id(UUID.randomUUID()).student(student)
                .course(course).status("ACTIVE").enrolledAt(Instant.now()).build();
        EnrollmentDtos.EnrollmentResponse response = new EnrollmentDtos.EnrollmentResponse(
                saved.getId(), studentId, "John Doe", courseId, "Spring Boot", "ACTIVE", saved.getEnrolledAt()
        );

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(enrollmentMapper.toEntity(request)).thenReturn(enrollment);
        when(enrollmentRepository.save(enrollment)).thenReturn(saved);
        when(enrollmentMapper.toResponse(saved)).thenReturn(response);

        EnrollmentDtos.EnrollmentResponse result = enrollmentService.create(request);

        assertThat(result).isEqualTo(response);
        verify(enrollmentRepository).save(enrollment);
    }

    @Test
    void create_whenStudentNotFound_shouldThrowException() {
        UUID studentId = UUID.randomUUID();
        EnrollmentDtos.EnrollmentCreateRequest request = new EnrollmentDtos.EnrollmentCreateRequest(
                studentId, UUID.randomUUID(), "ACTIVE"
        );

        when(studentRepository.findById(studentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Student not found");

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void create_whenCourseNotFound_shouldThrowException() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        EnrollmentDtos.EnrollmentCreateRequest request = new EnrollmentDtos.EnrollmentCreateRequest(
                studentId, courseId, "ACTIVE"
        );

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(Student.builder().id(studentId).build()));
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Course not found");

        verify(enrollmentRepository, never()).save(any());
    }

    // ─── getById ──────────────────────────────────────────────────────────────

    @Test
    void getById_shouldReturnResponse() {
        UUID id = UUID.randomUUID();
        Enrollment enrollment = Enrollment.builder().id(id).status("ACTIVE").build();
        EnrollmentDtos.EnrollmentResponse response = new EnrollmentDtos.EnrollmentResponse(
                id, null, null, null, null, "ACTIVE", Instant.now()
        );

        when(enrollmentRepository.findById(id)).thenReturn(Optional.of(enrollment));
        when(enrollmentMapper.toResponse(enrollment)).thenReturn(response);

        EnrollmentDtos.EnrollmentResponse result = enrollmentService.getById(id);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getById_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(enrollmentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.getById(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Enrollment not found");
    }

    // ─── getAll ───────────────────────────────────────────────────────────────

    @Test
    void getAll_shouldReturnAllResponses() {
        Enrollment e1 = Enrollment.builder().id(UUID.randomUUID()).status("ACTIVE").build();
        Enrollment e2 = Enrollment.builder().id(UUID.randomUUID()).status("COMPLETED").build();
        EnrollmentDtos.EnrollmentResponse r1 = new EnrollmentDtos.EnrollmentResponse(
                e1.getId(), null, null, null, null, "ACTIVE", Instant.now()
        );
        EnrollmentDtos.EnrollmentResponse r2 = new EnrollmentDtos.EnrollmentResponse(
                e2.getId(), null, null, null, null, "COMPLETED", Instant.now()
        );

        when(enrollmentRepository.findAll()).thenReturn(List.of(e1, e2));
        when(enrollmentMapper.toResponse(e1)).thenReturn(r1);
        when(enrollmentMapper.toResponse(e2)).thenReturn(r2);

        List<EnrollmentDtos.EnrollmentResponse> result = enrollmentService.getAll();

        assertThat(result).hasSize(2).containsExactly(r1, r2);
    }

    // ─── update ───────────────────────────────────────────────────────────────

    @Test
    void update_shouldUpdateAndReturnResponse() {
        UUID id = UUID.randomUUID();
        Enrollment enrollment = Enrollment.builder().id(id).status("ACTIVE").build();
        EnrollmentDtos.EnrollmentUpdateRequest request = new EnrollmentDtos.EnrollmentUpdateRequest("COMPLETED");
        EnrollmentDtos.EnrollmentResponse response = new EnrollmentDtos.EnrollmentResponse(
                id, null, null, null, null, "COMPLETED", Instant.now()
        );

        when(enrollmentRepository.findById(id)).thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(enrollment)).thenReturn(enrollment);
        when(enrollmentMapper.toResponse(enrollment)).thenReturn(response);

        EnrollmentDtos.EnrollmentResponse result = enrollmentService.update(id, request);

        assertThat(result).isEqualTo(response);
        verify(enrollmentMapper).updateEntity(request, enrollment);
    }

    @Test
    void update_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        EnrollmentDtos.EnrollmentUpdateRequest request = new EnrollmentDtos.EnrollmentUpdateRequest("COMPLETED");

        when(enrollmentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.update(id, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Enrollment not found");
    }

    // ─── delete ───────────────────────────────────────────────────────────────

    @Test
    void delete_shouldDeleteSuccessfully() {
        UUID id = UUID.randomUUID();
        when(enrollmentRepository.existsById(id)).thenReturn(true);

        enrollmentService.delete(id);

        verify(enrollmentRepository).deleteById(id);
    }

    @Test
    void delete_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(enrollmentRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> enrollmentService.delete(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Enrollment not found");

        verify(enrollmentRepository, never()).deleteById(any());
    }

    // ─── getByStudentId ───────────────────────────────────────────────────────

    @Test
    void getByStudentId_shouldReturnList() {
        UUID studentId = UUID.randomUUID();
        Enrollment enrollment = Enrollment.builder().id(UUID.randomUUID()).status("ACTIVE").build();
        EnrollmentDtos.EnrollmentResponse response = new EnrollmentDtos.EnrollmentResponse(
                enrollment.getId(), studentId, null, null, null, "ACTIVE", Instant.now()
        );

        when(enrollmentRepository.findByStudentId(studentId)).thenReturn(List.of(enrollment));
        when(enrollmentMapper.toResponse(enrollment)).thenReturn(response);

        List<EnrollmentDtos.EnrollmentResponse> result = enrollmentService.getByStudentId(studentId);

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getByStatus ──────────────────────────────────────────────────────────

    @Test
    void getByStatus_shouldReturnList() {
        Enrollment enrollment = Enrollment.builder().id(UUID.randomUUID()).status("ACTIVE").build();
        EnrollmentDtos.EnrollmentResponse response = new EnrollmentDtos.EnrollmentResponse(
                enrollment.getId(), null, null, null, null, "ACTIVE", Instant.now()
        );

        when(enrollmentRepository.findByStatus("ACTIVE")).thenReturn(List.of(enrollment));
        when(enrollmentMapper.toResponse(enrollment)).thenReturn(response);

        List<EnrollmentDtos.EnrollmentResponse> result = enrollmentService.getByStatus("ACTIVE");

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getByStudentIdAndStatus ──────────────────────────────────────────────

    @Test
    void getByStudentIdAndStatus_shouldReturnList() {
        UUID studentId = UUID.randomUUID();
        Enrollment enrollment = Enrollment.builder().id(UUID.randomUUID()).status("ACTIVE").build();
        EnrollmentDtos.EnrollmentResponse response = new EnrollmentDtos.EnrollmentResponse(
                enrollment.getId(), studentId, null, null, null, "ACTIVE", Instant.now()
        );

        when(enrollmentRepository.findByStudentIdAndStatus(studentId, "ACTIVE")).thenReturn(List.of(enrollment));
        when(enrollmentMapper.toResponse(enrollment)).thenReturn(response);

        List<EnrollmentDtos.EnrollmentResponse> result = enrollmentService.getByStudentIdAndStatus(studentId, "ACTIVE");

        assertThat(result).hasSize(1).containsExactly(response);
    }
}