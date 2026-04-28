package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.AssessmentDtos;
import edu.unimag.Lms.entities.Assessment;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Student;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {AssessmentMapperImpl.class})
class AssessmentMapperTest {

    @Autowired
    private AssessmentMapper assessmentMapper;

    // ─── toResponse ───────────────────────────────────────────────────────────

    @Test
    void toResponse_shouldMapAllFields() {
        Student student = Student.builder()
                .id(UUID.randomUUID())
                .fullName("John Doe")
                .build();

        Course course = Course.builder()
                .id(UUID.randomUUID())
                .title("Spring Boot")
                .build();

        Assessment assessment = Assessment.builder()
                .id(UUID.randomUUID())
                .student(student)
                .course(course)
                .type("EXAM")
                .score(8)
                .takenAt(Instant.now())
                .build();

        AssessmentDtos.AssessmentResponse response = assessmentMapper.toResponse(assessment);

        assertThat(response.id()).isEqualTo(assessment.getId());
        assertThat(response.studentId()).isEqualTo(student.getId());
        assertThat(response.studentName()).isEqualTo(student.getFullName());
        assertThat(response.courseId()).isEqualTo(course.getId());
        assertThat(response.courseTitle()).isEqualTo(course.getTitle());
        assertThat(response.type()).isEqualTo(assessment.getType());
        assertThat(response.score()).isEqualTo(assessment.getScore());
        assertThat(response.takenAt()).isEqualTo(assessment.getTakenAt());
    }

    @Test
    void toResponse_whenStudentIsNull_shouldReturnNullStudentFields() {
        Assessment assessment = Assessment.builder()
                .id(UUID.randomUUID())
                .student(null)
                .course(Course.builder().id(UUID.randomUUID()).title("Spring Boot").build())
                .type("QUIZ")
                .score(5)
                .takenAt(Instant.now())
                .build();

        AssessmentDtos.AssessmentResponse response = assessmentMapper.toResponse(assessment);

        assertThat(response.studentId()).isNull();
        assertThat(response.studentName()).isNull();
    }

    // ─── toEntity ─────────────────────────────────────────────────────────────

    @Test
    void toEntity_shouldMapTypeAndScore() {
        AssessmentDtos.AssessmentCreateRequest request = new AssessmentDtos.AssessmentCreateRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "EXAM",
                9
        );

        Assessment assessment = assessmentMapper.toEntity(request);

        assertThat(assessment.getType()).isEqualTo(request.type());
        assertThat(assessment.getScore()).isEqualTo(request.score());
    }

    @Test
    void toEntity_shouldIgnoreIdStudentCourseTakenAt() {
        AssessmentDtos.AssessmentCreateRequest request = new AssessmentDtos.AssessmentCreateRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "QUIZ",
                7
        );

        Assessment assessment = assessmentMapper.toEntity(request);

        assertThat(assessment.getId()).isNull();
        assertThat(assessment.getStudent()).isNull();
        assertThat(assessment.getCourse()).isNull();
        assertThat(assessment.getTakenAt()).isNull();
    }

    // ─── updateEntity ─────────────────────────────────────────────────────────

    @Test
    void updateEntity_shouldUpdateTypeAndScore() {
        Assessment assessment = Assessment.builder()
                .id(UUID.randomUUID())
                .type("EXAM")
                .score(5)
                .takenAt(Instant.now())
                .build();

        AssessmentDtos.AssessmentUpdateRequest request = new AssessmentDtos.AssessmentUpdateRequest(
                "QUIZ",
                10
        );

        assessmentMapper.updateEntity(request, assessment);

        assertThat(assessment.getType()).isEqualTo("QUIZ");
        assertThat(assessment.getScore()).isEqualTo(10);
    }

    @Test
    void updateEntity_shouldNotModifyIdOrTakenAt() {
        UUID originalId = UUID.randomUUID();
        Instant originalTakenAt = Instant.now();

        Assessment assessment = Assessment.builder()
                .id(originalId)
                .type("EXAM")
                .score(5)
                .takenAt(originalTakenAt)
                .build();

        AssessmentDtos.AssessmentUpdateRequest request = new AssessmentDtos.AssessmentUpdateRequest(
                "QUIZ",
                10
        );

        assessmentMapper.updateEntity(request, assessment);

        assertThat(assessment.getId()).isEqualTo(originalId);
        assertThat(assessment.getTakenAt()).isEqualTo(originalTakenAt);
    }
}