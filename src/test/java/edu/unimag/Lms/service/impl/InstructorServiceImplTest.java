package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.InstructorDtos;
import edu.unimag.Lms.api.dtos.InstructorProfileDtos;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.repository.InstructorRepository;
import edu.unimag.Lms.service.mapper.InstructorMapper;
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
class InstructorServiceImplTest {

    @Mock
    private InstructorRepository instructorRepository;
    @Mock
    private InstructorMapper instructorMapper;

    @InjectMocks
    private InstructorServiceImpl instructorService;

    // ─── create ───────────────────────────────────────────────────────────────

    @Test
    void create_shouldSaveAndReturnResponse() {
        InstructorDtos.InstructorCreateRequest request = new InstructorDtos.InstructorCreateRequest(
                "Jane Doe", "jane@mail.com"
        );

        Instructor instructor = Instructor.builder().fullName("Jane Doe").email("jane@mail.com").build();
        Instructor saved = Instructor.builder().id(UUID.randomUUID()).fullName("Jane Doe")
                .email("jane@mail.com").createdAt(Instant.now()).updatedAt(Instant.now()).build();
        InstructorDtos.InstructorResponse response = new InstructorDtos.InstructorResponse(
                saved.getId(), "Jane Doe", "jane@mail.com", saved.getCreatedAt(), saved.getUpdatedAt()
        );

        when(instructorMapper.toEntity(request)).thenReturn(instructor);
        when(instructorRepository.save(instructor)).thenReturn(saved);
        when(instructorMapper.toResponse(saved)).thenReturn(response);

        InstructorDtos.InstructorResponse result = instructorService.create(request);

        assertThat(result).isEqualTo(response);
        verify(instructorRepository).save(instructor);
    }

    // ─── getById ──────────────────────────────────────────────────────────────

    @Test
    void getById_shouldReturnResponse() {
        UUID id = UUID.randomUUID();
        Instructor instructor = Instructor.builder().id(id).fullName("Jane Doe").email("jane@mail.com").build();
        InstructorDtos.InstructorResponse response = new InstructorDtos.InstructorResponse(
                id, "Jane Doe", "jane@mail.com", Instant.now(), Instant.now()
        );

        when(instructorRepository.findById(id)).thenReturn(Optional.of(instructor));
        when(instructorMapper.toResponse(instructor)).thenReturn(response);

        InstructorDtos.InstructorResponse result = instructorService.getById(id);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getById_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(instructorRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> instructorService.getById(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Instructor not found");
    }

    // ─── getAll ───────────────────────────────────────────────────────────────

    @Test
    void getAll_shouldReturnAllResponses() {
        Instructor i1 = Instructor.builder().id(UUID.randomUUID()).fullName("Jane Doe").build();
        Instructor i2 = Instructor.builder().id(UUID.randomUUID()).fullName("John Smith").build();
        InstructorDtos.InstructorResponse r1 = new InstructorDtos.InstructorResponse(
                i1.getId(), "Jane Doe", null, Instant.now(), Instant.now()
        );
        InstructorDtos.InstructorResponse r2 = new InstructorDtos.InstructorResponse(
                i2.getId(), "John Smith", null, Instant.now(), Instant.now()
        );

        when(instructorRepository.findAll()).thenReturn(List.of(i1, i2));
        when(instructorMapper.toResponse(i1)).thenReturn(r1);
        when(instructorMapper.toResponse(i2)).thenReturn(r2);

        List<InstructorDtos.InstructorResponse> result = instructorService.getAll();

        assertThat(result).hasSize(2).containsExactly(r1, r2);
    }

    // ─── update ───────────────────────────────────────────────────────────────

    @Test
    void update_shouldUpdateAndReturnResponse() {
        UUID id = UUID.randomUUID();
        Instructor instructor = Instructor.builder().id(id).fullName("Old Name").email("old@mail.com").build();
        InstructorDtos.InstructorUpdateRequest request = new InstructorDtos.InstructorUpdateRequest(
                "New Name", "new@mail.com"
        );
        InstructorDtos.InstructorResponse response = new InstructorDtos.InstructorResponse(
                id, "New Name", "new@mail.com", Instant.now(), Instant.now()
        );

        when(instructorRepository.findById(id)).thenReturn(Optional.of(instructor));
        when(instructorRepository.save(instructor)).thenReturn(instructor);
        when(instructorMapper.toResponse(instructor)).thenReturn(response);

        InstructorDtos.InstructorResponse result = instructorService.update(id, request);

        assertThat(result).isEqualTo(response);
        verify(instructorMapper).updateEntity(request, instructor);
    }

    @Test
    void update_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        InstructorDtos.InstructorUpdateRequest request = new InstructorDtos.InstructorUpdateRequest(
                "New Name", "new@mail.com"
        );

        when(instructorRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> instructorService.update(id, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Instructor not found");
    }

    // ─── delete ───────────────────────────────────────────────────────────────

    @Test
    void delete_shouldDeleteSuccessfully() {
        UUID id = UUID.randomUUID();
        when(instructorRepository.existsById(id)).thenReturn(true);

        instructorService.delete(id);

        verify(instructorRepository).deleteById(id);
    }

    @Test
    void delete_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(instructorRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> instructorService.delete(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Instructor not found");

        verify(instructorRepository, never()).deleteById(any());
    }

    // ─── getWithProfile ───────────────────────────────────────────────────────

    @Test
    void getWithProfile_shouldReturnWithProfileResponse() {
        UUID id = UUID.randomUUID();
        Instructor instructor = Instructor.builder().id(id).fullName("Jane Doe").build();
        InstructorDtos.InstructorWithProfileResponse response = new InstructorDtos.InstructorWithProfileResponse(
                id, "Jane Doe", "jane@mail.com",
                new InstructorProfileDtos.InstructorProfileResponse(UUID.randomUUID(), id, "300", "Expert dev"),
                Instant.now(), Instant.now()
        );

        when(instructorRepository.findById(id)).thenReturn(Optional.of(instructor));
        when(instructorMapper.toWithProfileResponse(instructor)).thenReturn(response);

        InstructorDtos.InstructorWithProfileResponse result = instructorService.getWithProfile(id);

        assertThat(result).isEqualTo(response);
        assertThat(result.profile()).isNotNull();
    }

    @Test
    void getWithProfile_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(instructorRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> instructorService.getWithProfile(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Instructor not found");
    }

    // ─── getInstructorsWithACourse ────────────────────────────────────────────

    @Test
    void getInstructorsWithACourse_shouldReturnList() {
        Instructor i1 = Instructor.builder().id(UUID.randomUUID()).fullName("Jane Doe").build();
        Instructor i2 = Instructor.builder().id(UUID.randomUUID()).fullName("John Smith").build();
        InstructorDtos.InstructorResponse r1 = new InstructorDtos.InstructorResponse(
                i1.getId(), "Jane Doe", null, Instant.now(), Instant.now()
        );
        InstructorDtos.InstructorResponse r2 = new InstructorDtos.InstructorResponse(
                i2.getId(), "John Smith", null, Instant.now(), Instant.now()
        );

        when(instructorRepository.findInstructorsWithACourse()).thenReturn(List.of(i1, i2));
        when(instructorMapper.toResponse(i1)).thenReturn(r1);
        when(instructorMapper.toResponse(i2)).thenReturn(r2);

        List<InstructorDtos.InstructorResponse> result = instructorService.getInstructorsWithACourse();

        assertThat(result).hasSize(2).containsExactly(r1, r2);
    }
}