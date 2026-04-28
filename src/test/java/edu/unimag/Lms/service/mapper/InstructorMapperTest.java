package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.InstructorDtos;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.entities.InstructorProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {InstructorMapperImpl.class, InstructorProfileMapperImpl.class})
class InstructorMapperTest {

    @Autowired
    private InstructorMapper instructorMapper;

    // ─── toResponse ───────────────────────────────────────────────────────────

    @Test
    void toResponse_shouldMapAllFields() {
        Instructor instructor = Instructor.builder()
                .id(UUID.randomUUID())
                .fullName("Jane Doe")
                .email("jane@mail.com")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        InstructorDtos.InstructorResponse response = instructorMapper.toResponse(instructor);

        assertThat(response.id()).isEqualTo(instructor.getId());
        assertThat(response.fullName()).isEqualTo(instructor.getFullName());
        assertThat(response.email()).isEqualTo(instructor.getEmail());
        assertThat(response.createdAt()).isEqualTo(instructor.getCreatedAt());
        assertThat(response.updatedAt()).isEqualTo(instructor.getUpdatedAt());
    }

    // ─── toWithProfileResponse ────────────────────────────────────────────────

    @Test
    void toWithProfileResponse_shouldMapProfile() {
        Instructor instructor = Instructor.builder()
                .id(UUID.randomUUID())
                .fullName("Jane Doe")
                .email("jane@mail.com")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        InstructorProfile profile = InstructorProfile.builder()
                .id(UUID.randomUUID())
                .instructor(instructor)
                .phone("3001234567")
                .bio("Experienced developer")
                .build();

        instructor.setProfile(profile);

        InstructorDtos.InstructorWithProfileResponse response = instructorMapper.toWithProfileResponse(instructor);

        assertThat(response.id()).isEqualTo(instructor.getId());
        assertThat(response.profile()).isNotNull();
        assertThat(response.profile().phone()).isEqualTo(profile.getPhone());
        assertThat(response.profile().bio()).isEqualTo(profile.getBio());
    }

    @Test
    void toWithProfileResponse_whenProfileIsNull_shouldReturnNullProfile() {
        Instructor instructor = Instructor.builder()
                .id(UUID.randomUUID())
                .fullName("Jane Doe")
                .email("jane@mail.com")
                .profile(null)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        InstructorDtos.InstructorWithProfileResponse response = instructorMapper.toWithProfileResponse(instructor);

        assertThat(response.profile()).isNull();
    }

    // ─── toEntity ─────────────────────────────────────────────────────────────

    @Test
    void toEntity_shouldMapFullNameAndEmail() {
        InstructorDtos.InstructorCreateRequest request = new InstructorDtos.InstructorCreateRequest(
                "Jane Doe",
                "jane@mail.com"
        );

        Instructor instructor = instructorMapper.toEntity(request);

        assertThat(instructor.getFullName()).isEqualTo(request.fullName());
        assertThat(instructor.getEmail()).isEqualTo(request.email());
    }

    @Test
    void toEntity_shouldIgnoreIdProfileCoursesTimestamps() {
        InstructorDtos.InstructorCreateRequest request = new InstructorDtos.InstructorCreateRequest(
                "Jane Doe",
                "jane@mail.com"
        );

        Instructor instructor = instructorMapper.toEntity(request);

        assertThat(instructor.getId()).isNull();
        assertThat(instructor.getProfile()).isNull();
        assertThat(instructor.getCourses()).isNull();
        assertThat(instructor.getCreatedAt()).isNull();
        assertThat(instructor.getUpdatedAt()).isNull();
    }

    // ─── updateEntity ─────────────────────────────────────────────────────────

    @Test
    void updateEntity_shouldUpdateFullNameAndEmail() {
        Instructor instructor = Instructor.builder()
                .id(UUID.randomUUID())
                .fullName("Old Name")
                .email("old@mail.com")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        InstructorDtos.InstructorUpdateRequest request = new InstructorDtos.InstructorUpdateRequest(
                "New Name",
                "new@mail.com"
        );

        instructorMapper.updateEntity(request, instructor);

        assertThat(instructor.getFullName()).isEqualTo("New Name");
        assertThat(instructor.getEmail()).isEqualTo("new@mail.com");
    }

    @Test
    void updateEntity_shouldNotModifyIdOrTimestamps() {
        UUID originalId = UUID.randomUUID();
        Instant originalCreatedAt = Instant.now();

        Instructor instructor = Instructor.builder()
                .id(originalId)
                .fullName("Old Name")
                .email("old@mail.com")
                .createdAt(originalCreatedAt)
                .updatedAt(Instant.now())
                .build();

        InstructorDtos.InstructorUpdateRequest request = new InstructorDtos.InstructorUpdateRequest(
                "New Name",
                "new@mail.com"
        );

        instructorMapper.updateEntity(request, instructor);

        assertThat(instructor.getId()).isEqualTo(originalId);
        assertThat(instructor.getCreatedAt()).isEqualTo(originalCreatedAt);
    }
}