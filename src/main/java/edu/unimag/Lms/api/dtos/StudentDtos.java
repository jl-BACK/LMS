package edu.unimag.Lms.api.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public class StudentDtos {

    // usado en: save()
    public record StudentCreateRequest(
            @NotBlank(message = "Full name is required") String fullName,
            @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email
    ) implements Serializable {}

    // usado en: save() para actualizar
    public record StudentUpdateRequest(
            @NotBlank(message = "Full name is required") String fullName,
            @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email
    ) implements Serializable {}

    // usado en: findByFullName, findByCourseId
    public record StudentResponse(
            UUID id,
            String fullName,
            String email,
            Instant createdAt,
            Instant updatedAt
    ) implements Serializable {}
}