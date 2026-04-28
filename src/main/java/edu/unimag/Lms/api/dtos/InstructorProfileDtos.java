package edu.unimag.Lms.api.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.UUID;

public class InstructorProfileDtos {

    // usado en: save()
    public record InstructorProfileCreateRequest(
            @NotNull(message = "Instructor ID is required") UUID instructorId,
            @NotBlank(message = "Phone is required") String phone,
            @NotBlank(message = "Bio is required") String bio
    ) implements Serializable {}

    // usado en: save() para actualizar
    public record InstructorProfileUpdateRequest(
            @NotBlank(message = "Phone is required") String phone,
            @NotBlank(message = "Bio is required") String bio
    ) implements Serializable {}

    // usado en: findByInstructorId
    public record InstructorProfileResponse(
            UUID id,
            UUID instructorId,
            String phone,
            String bio
    ) implements Serializable {}
}