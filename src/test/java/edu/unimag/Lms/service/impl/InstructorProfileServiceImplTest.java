package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.InstructorProfileDtos;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.entities.InstructorProfile;
import edu.unimag.Lms.repository.InstructorProfileRepository;
import edu.unimag.Lms.repository.InstructorRepository;
import edu.unimag.Lms.service.mapper.InstructorProfileMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InstructorProfileServiceImplTest {

    @Mock
    private InstructorProfileRepository instructorProfileRepository;
    @Mock
    private InstructorRepository instructorRepository;
    @Mock
    private InstructorProfileMapper instructorProfileMapper;

    @InjectMocks
    private InstructorProfileServiceImpl instructorProfileService;

    // ─── create ───────────────────────────────────────────────────────────────

    @Test
    void create_shouldSaveAndReturnResponse() {
        UUID instructorId = UUID.randomUUID();
        InstructorProfileDtos.InstructorProfileCreateRequest request =
                new InstructorProfileDtos.InstructorProfileCreateRequest(instructorId, "3001234567", "Expert dev");

        Instructor instructor = Instructor.builder().id(instructorId).fullName("Jane Doe").build();
        InstructorProfile profile = InstructorProfile.builder().phone("3001234567").bio("Expert dev").build();
        InstructorProfile saved = InstructorProfile.builder().id(UUID.randomUUID())
                .instructor(instructor).phone("3001234567").bio("Expert dev").build();
        InstructorProfileDtos.InstructorProfileResponse response = new InstructorProfileDtos.InstructorProfileResponse(
                saved.getId(), instructorId, "3001234567", "Expert dev"
        );

        when(instructorRepository.findById(instructorId)).thenReturn(Optional.of(instructor));
        when(instructorProfileMapper.toEntity(request)).thenReturn(profile);
        when(instructorProfileRepository.save(profile)).thenReturn(saved);
        when(instructorProfileMapper.toResponse(saved)).thenReturn(response);

        InstructorProfileDtos.InstructorProfileResponse result = instructorProfileService.create(request);

        assertThat(result).isEqualTo(response);
        verify(instructorProfileRepository).save(profile);
    }

    @Test
    void create_whenInstructorNotFound_shouldThrowException() {
        UUID instructorId = UUID.randomUUID();
        InstructorProfileDtos.InstructorProfileCreateRequest request =
                new InstructorProfileDtos.InstructorProfileCreateRequest(instructorId, "3001234567", "Expert dev");

        when(instructorRepository.findById(instructorId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> instructorProfileService.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Instructor not found");

        verify(instructorProfileRepository, never()).save(any());
    }

    // ─── getById ──────────────────────────────────────────────────────────────

    @Test
    void getById_shouldReturnResponse() {
        UUID id = UUID.randomUUID();
        InstructorProfile profile = InstructorProfile.builder().id(id).phone("3001234567").bio("Expert dev").build();
        InstructorProfileDtos.InstructorProfileResponse response = new InstructorProfileDtos.InstructorProfileResponse(
                id, null, "3001234567", "Expert dev"
        );

        when(instructorProfileRepository.findById(id)).thenReturn(Optional.of(profile));
        when(instructorProfileMapper.toResponse(profile)).thenReturn(response);

        InstructorProfileDtos.InstructorProfileResponse result = instructorProfileService.getById(id);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getById_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(instructorProfileRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> instructorProfileService.getById(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("InstructorProfile not found");
    }

    // ─── getAll ───────────────────────────────────────────────────────────────

    @Test
    void getAll_shouldReturnAllResponses() {
        InstructorProfile p1 = InstructorProfile.builder().id(UUID.randomUUID()).phone("300").bio("Bio 1").build();
        InstructorProfile p2 = InstructorProfile.builder().id(UUID.randomUUID()).phone("301").bio("Bio 2").build();
        InstructorProfileDtos.InstructorProfileResponse r1 = new InstructorProfileDtos.InstructorProfileResponse(
                p1.getId(), null, "300", "Bio 1"
        );
        InstructorProfileDtos.InstructorProfileResponse r2 = new InstructorProfileDtos.InstructorProfileResponse(
                p2.getId(), null, "301", "Bio 2"
        );

        when(instructorProfileRepository.findAll()).thenReturn(List.of(p1, p2));
        when(instructorProfileMapper.toResponse(p1)).thenReturn(r1);
        when(instructorProfileMapper.toResponse(p2)).thenReturn(r2);

        List<InstructorProfileDtos.InstructorProfileResponse> result = instructorProfileService.getAll();

        assertThat(result).hasSize(2).containsExactly(r1, r2);
    }

    // ─── update ───────────────────────────────────────────────────────────────

    @Test
    void update_shouldUpdateAndReturnResponse() {
        UUID id = UUID.randomUUID();
        InstructorProfile profile = InstructorProfile.builder().id(id).phone("300").bio("Old bio").build();
        InstructorProfileDtos.InstructorProfileUpdateRequest request =
                new InstructorProfileDtos.InstructorProfileUpdateRequest("301", "New bio");
        InstructorProfileDtos.InstructorProfileResponse response = new InstructorProfileDtos.InstructorProfileResponse(
                id, null, "301", "New bio"
        );

        when(instructorProfileRepository.findById(id)).thenReturn(Optional.of(profile));
        when(instructorProfileRepository.save(profile)).thenReturn(profile);
        when(instructorProfileMapper.toResponse(profile)).thenReturn(response);

        InstructorProfileDtos.InstructorProfileResponse result = instructorProfileService.update(id, request);

        assertThat(result).isEqualTo(response);
        verify(instructorProfileMapper).updateEntity(request, profile);
    }

    @Test
    void update_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        InstructorProfileDtos.InstructorProfileUpdateRequest request =
                new InstructorProfileDtos.InstructorProfileUpdateRequest("301", "New bio");

        when(instructorProfileRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> instructorProfileService.update(id, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("InstructorProfile not found");
    }

    // ─── delete ───────────────────────────────────────────────────────────────

    @Test
    void delete_shouldDeleteSuccessfully() {
        UUID id = UUID.randomUUID();
        when(instructorProfileRepository.existsById(id)).thenReturn(true);

        instructorProfileService.delete(id);

        verify(instructorProfileRepository).deleteById(id);
    }

    @Test
    void delete_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(instructorProfileRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> instructorProfileService.delete(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("InstructorProfile not found");

        verify(instructorProfileRepository, never()).deleteById(any());
    }

    // ─── getByInstructorId ────────────────────────────────────────────────────

    @Test
    void getByInstructorId_shouldReturnResponse() {
        UUID instructorId = UUID.randomUUID();
        InstructorProfile profile = InstructorProfile.builder().id(UUID.randomUUID())
                .phone("3001234567").bio("Expert dev").build();
        InstructorProfileDtos.InstructorProfileResponse response = new InstructorProfileDtos.InstructorProfileResponse(
                profile.getId(), instructorId, "3001234567", "Expert dev"
        );

        when(instructorProfileRepository.findByInstructorId(instructorId)).thenReturn(Optional.of(profile));
        when(instructorProfileMapper.toResponse(profile)).thenReturn(response);

        InstructorProfileDtos.InstructorProfileResponse result = instructorProfileService.getByInstructorId(instructorId);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getByInstructorId_whenNotFound_shouldThrowException() {
        UUID instructorId = UUID.randomUUID();
        when(instructorProfileRepository.findByInstructorId(instructorId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> instructorProfileService.getByInstructorId(instructorId))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("InstructorProfile not found for instructor id");
    }
}