package edu.unimag.Lms.api.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public class InstructorDtos {

    // usado en: save()
    public record InstructorCreateRequest(
            @NotBlank(message = "Full name is required") String fullName,
            @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email
    ) implements Serializable {}

    // usado en: save() para actualizar
    public record InstructorUpdateRequest(
            @NotBlank(message = "Full name is required") String fullName,
            @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email
    ) implements Serializable {}

    // respuesta básica
    public record InstructorResponse(
            UUID id,
            String fullName,
            String email,
            Instant createdAt,
            Instant updatedAt
    ) implements Serializable {}

    // usado cuando se necesita el perfil completo del instructor
    // referencia InstructorProfileDtos que haremos después
    public record InstructorWithProfileResponse(
            UUID id,
            String fullName,
            String email,
            InstructorProfileDtos.InstructorProfileResponse profile,
            Instant createdAt,
            Instant updatedAt
    ) implements Serializable {}
}