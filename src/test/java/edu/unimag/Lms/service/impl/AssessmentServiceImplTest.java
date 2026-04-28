package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.AssessmentDtos;
import edu.unimag.Lms.entities.Assessment;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Student;
import edu.unimag.Lms.repository.AssessmentRepository;
import edu.unimag.Lms.repository.CourseRepository;
import edu.unimag.Lms.repository.StudentRepository;
import edu.unimag.Lms.service.mapper.AssessmentMapper;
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
class AssessmentServiceImplTest {

    @Mock
    private AssessmentRepository assessmentRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private AssessmentMapper assessmentMapper;

    @InjectMocks
    private AssessmentServiceImpl assessmentService;

    // ─── create ───────────────────────────────────────────────────────────────

    @Test
    void create_shouldSaveAndReturnResponse() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        AssessmentDtos.AssessmentCreateRequest request = new AssessmentDtos.AssessmentCreateRequest(
                studentId, courseId, "EXAM", 9
        );

        Student student = Student.builder().id(studentId).fullName("John Doe").build();
        Course course = Course.builder().id(courseId).title("Spring Boot").build();
        Assessment assessment = Assessment.builder().type("EXAM").score(9).build();
        Assessment saved = Assessment.builder().id(UUID.randomUUID()).type("EXAM").score(9)
                .student(student).course(course).takenAt(Instant.now()).build();
        AssessmentDtos.AssessmentResponse response = new AssessmentDtos.AssessmentResponse(
                saved.getId(), studentId, "John Doe", courseId, "Spring Boot", "EXAM", 9, saved.getTakenAt()
        );

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(assessmentMapper.toEntity(request)).thenReturn(assessment);
        when(assessmentRepository.save(assessment)).thenReturn(saved);
        when(assessmentMapper.toResponse(saved)).thenReturn(response);

        AssessmentDtos.AssessmentResponse result = assessmentService.create(request);

        assertThat(result).isEqualTo(response);
        verify(assessmentRepository).save(assessment);
    }

    @Test
    void create_whenStudentNotFound_shouldThrowException() {
        UUID studentId = UUID.randomUUID();
        AssessmentDtos.AssessmentCreateRequest request = new AssessmentDtos.AssessmentCreateRequest(
                studentId, UUID.randomUUID(), "EXAM", 9
        );

        when(studentRepository.findById(studentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assessmentService.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Student not found");

        verify(assessmentRepository, never()).save(any());
    }

    @Test
    void create_whenCourseNotFound_shouldThrowException() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        AssessmentDtos.AssessmentCreateRequest request = new AssessmentDtos.AssessmentCreateRequest(
                studentId, courseId, "EXAM", 9
        );

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(Student.builder().id(studentId).build()));
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assessmentService.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Course not found");

        verify(assessmentRepository, never()).save(any());
    }

    // ─── getById ──────────────────────────────────────────────────────────────

    @Test
    void getById_shouldReturnResponse() {
        UUID id = UUID.randomUUID();
        Assessment assessment = Assessment.builder().id(id).type("EXAM").score(9).build();
        AssessmentDtos.AssessmentResponse response = new AssessmentDtos.AssessmentResponse(
                id, UUID.randomUUID(), "John Doe", UUID.randomUUID(), "Spring Boot", "EXAM", 9, Instant.now()
        );

        when(assessmentRepository.findById(id)).thenReturn(Optional.of(assessment));
        when(assessmentMapper.toResponse(assessment)).thenReturn(response);

        AssessmentDtos.AssessmentResponse result = assessmentService.getById(id);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getById_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(assessmentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assessmentService.getById(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Assessment not found");
    }

    // ─── getAll ───────────────────────────────────────────────────────────────

    @Test
    void getAll_shouldReturnAllResponses() {
        Assessment a1 = Assessment.builder().id(UUID.randomUUID()).type("EXAM").score(8).build();
        Assessment a2 = Assessment.builder().id(UUID.randomUUID()).type("QUIZ").score(6).build();
        AssessmentDtos.AssessmentResponse r1 = new AssessmentDtos.AssessmentResponse(
                a1.getId(), null, null, null, null, "EXAM", 8, Instant.now()
        );
        AssessmentDtos.AssessmentResponse r2 = new AssessmentDtos.AssessmentResponse(
                a2.getId(), null, null, null, null, "QUIZ", 6, Instant.now()
        );

        when(assessmentRepository.findAll()).thenReturn(List.of(a1, a2));
        when(assessmentMapper.toResponse(a1)).thenReturn(r1);
        when(assessmentMapper.toResponse(a2)).thenReturn(r2);

        List<AssessmentDtos.AssessmentResponse> result = assessmentService.getAll();

        assertThat(result).hasSize(2).containsExactly(r1, r2);
    }

    // ─── update ───────────────────────────────────────────────────────────────

    @Test
    void update_shouldUpdateAndReturnResponse() {
        UUID id = UUID.randomUUID();
        Assessment assessment = Assessment.builder().id(id).type("EXAM").score(5).build();
        AssessmentDtos.AssessmentUpdateRequest request = new AssessmentDtos.AssessmentUpdateRequest("QUIZ", 10);
        AssessmentDtos.AssessmentResponse response = new AssessmentDtos.AssessmentResponse(
                id, null, null, null, null, "QUIZ", 10, Instant.now()
        );

        when(assessmentRepository.findById(id)).thenReturn(Optional.of(assessment));
        when(assessmentRepository.save(assessment)).thenReturn(assessment);
        when(assessmentMapper.toResponse(assessment)).thenReturn(response);

        AssessmentDtos.AssessmentResponse result = assessmentService.update(id, request);

        assertThat(result).isEqualTo(response);
        verify(assessmentMapper).updateEntity(request, assessment);
    }

    @Test
    void update_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        AssessmentDtos.AssessmentUpdateRequest request = new AssessmentDtos.AssessmentUpdateRequest("QUIZ", 10);

        when(assessmentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assessmentService.update(id, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Assessment not found");
    }

    // ─── delete ───────────────────────────────────────────────────────────────

    @Test
    void delete_shouldDeleteSuccessfully() {
        UUID id = UUID.randomUUID();
        when(assessmentRepository.existsById(id)).thenReturn(true);

        assessmentService.delete(id);

        verify(assessmentRepository).deleteById(id);
    }

    @Test
    void delete_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(assessmentRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> assessmentService.delete(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Assessment not found");

        verify(assessmentRepository, never()).deleteById(any());
    }

    // ─── getByStudentId ───────────────────────────────────────────────────────

    @Test
    void getByStudentId_shouldReturnList() {
        UUID studentId = UUID.randomUUID();
        Assessment assessment = Assessment.builder().id(UUID.randomUUID()).type("EXAM").score(8).build();
        AssessmentDtos.AssessmentResponse response = new AssessmentDtos.AssessmentResponse(
                assessment.getId(), studentId, null, null, null, "EXAM", 8, Instant.now()
        );

        when(assessmentRepository.findByStudentId(studentId)).thenReturn(List.of(assessment));
        when(assessmentMapper.toResponse(assessment)).thenReturn(response);

        List<AssessmentDtos.AssessmentResponse> result = assessmentService.getByStudentId(studentId);

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getByCourseId ────────────────────────────────────────────────────────

    @Test
    void getByCourseId_shouldReturnList() {
        UUID courseId = UUID.randomUUID();
        Assessment assessment = Assessment.builder().id(UUID.randomUUID()).type("QUIZ").score(7).build();
        AssessmentDtos.AssessmentResponse response = new AssessmentDtos.AssessmentResponse(
                assessment.getId(), null, null, courseId, null, "QUIZ", 7, Instant.now()
        );

        when(assessmentRepository.findByCourseId(courseId)).thenReturn(List.of(assessment));
        when(assessmentMapper.toResponse(assessment)).thenReturn(response);

        List<AssessmentDtos.AssessmentResponse> result = assessmentService.getByCourseId(courseId);

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getByType ────────────────────────────────────────────────────────────

    @Test
    void getByType_shouldReturnList() {
        Assessment assessment = Assessment.builder().id(UUID.randomUUID()).type("EXAM").score(9).build();
        AssessmentDtos.AssessmentResponse response = new AssessmentDtos.AssessmentResponse(
                assessment.getId(), null, null, null, null, "EXAM", 9, Instant.now()
        );

        when(assessmentRepository.findByType("EXAM")).thenReturn(List.of(assessment));
        when(assessmentMapper.toResponse(assessment)).thenReturn(response);

        List<AssessmentDtos.AssessmentResponse> result = assessmentService.getByType("EXAM");

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getHighScores ────────────────────────────────────────────────────────

    @Test
    void getHighScores_shouldReturnList() {
        Assessment assessment = Assessment.builder().id(UUID.randomUUID()).type("EXAM").score(10).build();
        AssessmentDtos.AssessmentResponse response = new AssessmentDtos.AssessmentResponse(
                assessment.getId(), null, null, null, null, "EXAM", 10, Instant.now()
        );

        when(assessmentRepository.findHighScores()).thenReturn(List.of(assessment));
        when(assessmentMapper.toResponse(assessment)).thenReturn(response);

        List<AssessmentDtos.AssessmentResponse> result = assessmentService.getHighScores();

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getByStudentHighScore ────────────────────────────────────────────────

    @Test
    void getByStudentHighScore_shouldReturnListOrderedByScore() {
        UUID studentId = UUID.randomUUID();
        Assessment a1 = Assessment.builder().id(UUID.randomUUID()).type("EXAM").score(10).build();
        Assessment a2 = Assessment.builder().id(UUID.randomUUID()).type("QUIZ").score(8).build();
        AssessmentDtos.AssessmentResponse r1 = new AssessmentDtos.AssessmentResponse(
                a1.getId(), studentId, null, null, null, "EXAM", 10, Instant.now()
        );
        AssessmentDtos.AssessmentResponse r2 = new AssessmentDtos.AssessmentResponse(
                a2.getId(), studentId, null, null, null, "QUIZ", 8, Instant.now()
        );

        when(assessmentRepository.findByStudentHighScore(studentId)).thenReturn(List.of(a1, a2));
        when(assessmentMapper.toResponse(a1)).thenReturn(r1);
        when(assessmentMapper.toResponse(a2)).thenReturn(r2);

        List<AssessmentDtos.AssessmentResponse> result = assessmentService.getByStudentHighScore(studentId);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).score()).isGreaterThanOrEqualTo(result.get(1).score());
    }
}