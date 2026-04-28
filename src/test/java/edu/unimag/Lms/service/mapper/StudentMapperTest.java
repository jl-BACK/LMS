package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.StudentDtos;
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
@ContextConfiguration(classes = {StudentMapperImpl.class})
class StudentMapperTest {

    @Autowired
    private StudentMapper studentMapper;

    // ─── toResponse ───────────────────────────────────────────────────────────

    @Test
    void toResponse_shouldMapAllFields() {
        Student student = Student.builder()
                .id(UUID.randomUUID())
                .fullName("John Doe")
                .email("john@mail.com")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        StudentDtos.StudentResponse response = studentMapper.toResponse(student);

        assertThat(response.id()).isEqualTo(student.getId());
        assertThat(response.fullName()).isEqualTo(student.getFullName());
        assertThat(response.email()).isEqualTo(student.getEmail());
        assertThat(response.createdAt()).isEqualTo(student.getCreatedAt());
        assertThat(response.updatedAt()).isEqualTo(student.getUpdatedAt());
    }

    // ─── toEntity ─────────────────────────────────────────────────────────────

    @Test
    void toEntity_shouldMapFullNameAndEmail() {
        StudentDtos.StudentCreateRequest request = new StudentDtos.StudentCreateRequest(
                "John Doe",
                "john@mail.com"
        );

        Student student = studentMapper.toEntity(request);

        assertThat(student.getFullName()).isEqualTo(request.fullName());
        assertThat(student.getEmail()).isEqualTo(request.email());
    }

    @Test
    void toEntity_shouldIgnoreIdEnrollmentsAssessmentsTimestamps() {
        StudentDtos.StudentCreateRequest request = new StudentDtos.StudentCreateRequest(
                "John Doe",
                "john@mail.com"
        );

        Student student = studentMapper.toEntity(request);

        assertThat(student.getId()).isNull();
        assertThat(student.getEnrollments()).isNull();
        assertThat(student.getAssessments()).isNull();
        assertThat(student.getCreatedAt()).isNull();
        assertThat(student.getUpdatedAt()).isNull();
    }

    // ─── updateEntity ─────────────────────────────────────────────────────────

    @Test
    void updateEntity_shouldUpdateFullNameAndEmail() {
        Student student = Student.builder()
                .id(UUID.randomUUID())
                .fullName("Old Name")
                .email("old@mail.com")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        StudentDtos.StudentUpdateRequest request = new StudentDtos.StudentUpdateRequest(
                "New Name",
                "new@mail.com"
        );

        studentMapper.updateEntity(request, student);

        assertThat(student.getFullName()).isEqualTo("New Name");
        assertThat(student.getEmail()).isEqualTo("new@mail.com");
    }

    @Test
    void updateEntity_shouldNotModifyIdOrTimestamps() {
        UUID originalId = UUID.randomUUID();
        Instant originalCreatedAt = Instant.now();

        Student student = Student.builder()
                .id(originalId)
                .fullName("Old Name")
                .email("old@mail.com")
                .createdAt(originalCreatedAt)
                .updatedAt(Instant.now())
                .build();

        StudentDtos.StudentUpdateRequest request = new StudentDtos.StudentUpdateRequest(
                "New Name",
                "new@mail.com"
        );

        studentMapper.updateEntity(request, student);

        assertThat(student.getId()).isEqualTo(originalId);
        assertThat(student.getCreatedAt()).isEqualTo(originalCreatedAt);
    }
}