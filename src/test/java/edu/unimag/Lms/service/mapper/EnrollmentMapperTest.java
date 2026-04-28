package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.EnrollmentDtos;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Enrollment;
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
@ContextConfiguration(classes = {EnrollmentMapperImpl.class})
class EnrollmentMapperTest {

    @Autowired
    private EnrollmentMapper enrollmentMapper;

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

        Enrollment enrollment = Enrollment.builder()
                .id(UUID.randomUUID())
                .student(student)
                .course(course)
                .status("ACTIVE")
                .enrolledAt(Instant.now())
                .build();

        EnrollmentDtos.EnrollmentResponse response = enrollmentMapper.toResponse(enrollment);

        assertThat(response.id()).isEqualTo(enrollment.getId());
        assertThat(response.studentId()).isEqualTo(student.getId());
        assertThat(response.studentName()).isEqualTo(student.getFullName());
        assertThat(response.courseId()).isEqualTo(course.getId());
        assertThat(response.courseTitle()).isEqualTo(course.getTitle());
        assertThat(response.status()).isEqualTo(enrollment.getStatus());
        assertThat(response.enrolledAt()).isEqualTo(enrollment.getEnrolledAt());
    }

    @Test
    void toResponse_whenStudentIsNull_shouldReturnNullStudentFields() {
        Enrollment enrollment = Enrollment.builder()
                .id(UUID.randomUUID())
                .student(null)
                .course(Course.builder().id(UUID.randomUUID()).title("Spring Boot").build())
                .status("ACTIVE")
                .enrolledAt(Instant.now())
                .build();

        EnrollmentDtos.EnrollmentResponse response = enrollmentMapper.toResponse(enrollment);

        assertThat(response.studentId()).isNull();
        assertThat(response.studentName()).isNull();
    }

    // ─── toEntity ─────────────────────────────────────────────────────────────

    @Test
    void toEntity_shouldMapStatus() {
        EnrollmentDtos.EnrollmentCreateRequest request = new EnrollmentDtos.EnrollmentCreateRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "ACTIVE"
        );

        Enrollment enrollment = enrollmentMapper.toEntity(request);

        assertThat(enrollment.getStatus()).isEqualTo(request.status());
    }

    @Test
    void toEntity_shouldIgnoreIdStudentCourseEnrolledAt() {
        EnrollmentDtos.EnrollmentCreateRequest request = new EnrollmentDtos.EnrollmentCreateRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "ACTIVE"
        );

        Enrollment enrollment = enrollmentMapper.toEntity(request);

        assertThat(enrollment.getId()).isNull();
        assertThat(enrollment.getStudent()).isNull();
        assertThat(enrollment.getCourse()).isNull();
        assertThat(enrollment.getEnrolledAt()).isNull();
    }

    // ─── updateEntity ─────────────────────────────────────────────────────────

    @Test
    void updateEntity_shouldUpdateStatus() {
        Enrollment enrollment = Enrollment.builder()
                .id(UUID.randomUUID())
                .status("ACTIVE")
                .enrolledAt(Instant.now())
                .build();

        EnrollmentDtos.EnrollmentUpdateRequest request = new EnrollmentDtos.EnrollmentUpdateRequest(
                "COMPLETED"
        );

        enrollmentMapper.updateEntity(request, enrollment);

        assertThat(enrollment.getStatus()).isEqualTo("COMPLETED");
    }

    @Test
    void updateEntity_shouldNotModifyIdOrEnrolledAt() {
        UUID originalId = UUID.randomUUID();
        Instant originalEnrolledAt = Instant.now();

        Enrollment enrollment = Enrollment.builder()
                .id(originalId)
                .status("ACTIVE")
                .enrolledAt(originalEnrolledAt)
                .build();

        EnrollmentDtos.EnrollmentUpdateRequest request = new EnrollmentDtos.EnrollmentUpdateRequest(
                "COMPLETED"
        );

        enrollmentMapper.updateEntity(request, enrollment);

        assertThat(enrollment.getId()).isEqualTo(originalId);
        assertThat(enrollment.getEnrolledAt()).isEqualTo(originalEnrolledAt);
    }
}