package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.InstructorProfileDtos;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.entities.InstructorProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {InstructorProfileMapperImpl.class})
class InstructorProfileMapperTest {

    @Autowired
    private InstructorProfileMapper instructorProfileMapper;

    // ─── toResponse ───────────────────────────────────────────────────────────

    @Test
    void toResponse_shouldMapAllFields() {
        Instructor instructor = Instructor.builder()
                .id(UUID.randomUUID())
                .fullName("Jane Doe")
                .build();

        InstructorProfile profile = InstructorProfile.builder()
                .id(UUID.randomUUID())
                .instructor(instructor)
                .phone("3001234567")
                .bio("Experienced developer")
                .build();

        InstructorProfileDtos.InstructorProfileResponse response = instructorProfileMapper.toResponse(profile);

        assertThat(response.id()).isEqualTo(profile.getId());
        assertThat(response.instructorId()).isEqualTo(instructor.getId());
        assertThat(response.phone()).isEqualTo(profile.getPhone());
        assertThat(response.bio()).isEqualTo(profile.getBio());
    }

    @Test
    void toResponse_whenInstructorIsNull_shouldReturnNullInstructorId() {
        InstructorProfile profile = InstructorProfile.builder()
                .id(UUID.randomUUID())
                .instructor(null)
                .phone("3001234567")
                .bio("Experienced developer")
                .build();

        InstructorProfileDtos.InstructorProfileResponse response = instructorProfileMapper.toResponse(profile);

        assertThat(response.instructorId()).isNull();
    }

    // ─── toEntity ─────────────────────────────────────────────────────────────

    @Test
    void toEntity_shouldMapPhoneAndBio() {
        InstructorProfileDtos.InstructorProfileCreateRequest request =
                new InstructorProfileDtos.InstructorProfileCreateRequest(
                        UUID.randomUUID(),
                        "3001234567",
                        "Experienced developer"
                );

        InstructorProfile profile = instructorProfileMapper.toEntity(request);

        assertThat(profile.getPhone()).isEqualTo(request.phone());
        assertThat(profile.getBio()).isEqualTo(request.bio());
    }

    @Test
    void toEntity_shouldIgnoreIdAndInstructor() {
        InstructorProfileDtos.InstructorProfileCreateRequest request =
                new InstructorProfileDtos.InstructorProfileCreateRequest(
                        UUID.randomUUID(),
                        "3001234567",
                        "Experienced developer"
                );

        InstructorProfile profile = instructorProfileMapper.toEntity(request);

        assertThat(profile.getId()).isNull();
        assertThat(profile.getInstructor()).isNull();
    }

    // ─── updateEntity ─────────────────────────────────────────────────────────

    @Test
    void updateEntity_shouldUpdatePhoneAndBio() {
        InstructorProfile profile = InstructorProfile.builder()
                .id(UUID.randomUUID())
                .phone("3001234567")
                .bio("Old bio")
                .build();

        InstructorProfileDtos.InstructorProfileUpdateRequest request =
                new InstructorProfileDtos.InstructorProfileUpdateRequest(
                        "3009876543",
                        "New bio"
                );

        instructorProfileMapper.updateEntity(request, profile);

        assertThat(profile.getPhone()).isEqualTo("3009876543");
        assertThat(profile.getBio()).isEqualTo("New bio");
    }

    @Test
    void updateEntity_shouldNotModifyIdOrInstructor() {
        UUID originalId = UUID.randomUUID();
        Instructor instructor = Instructor.builder()
                .id(UUID.randomUUID())
                .build();

        InstructorProfile profile = InstructorProfile.builder()
                .id(originalId)
                .instructor(instructor)
                .phone("3001234567")
                .bio("Old bio")
                .build();

        InstructorProfileDtos.InstructorProfileUpdateRequest request =
                new InstructorProfileDtos.InstructorProfileUpdateRequest(
                        "3009876543",
                        "New bio"
                );

        instructorProfileMapper.updateEntity(request, profile);

        assertThat(profile.getId()).isEqualTo(originalId);
        assertThat(profile.getInstructor()).isEqualTo(instructor);
    }
}