package edu.unimag.Lms.api.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public class EnrollmentDtos {

    // usado en: save()
    public record EnrollmentCreateRequest(
            @NotNull(message = "Student ID is required") UUID studentId,
            @NotNull(message = "Course ID is required") UUID courseId,
            @NotBlank(message = "Status is required") String status
    ) implements Serializable {}

    // usado en: save() para actualizar
    public record EnrollmentUpdateRequest(
            @NotBlank(message = "Status is required") String status
    ) implements Serializable {}

    // usado en: findByStudentId, findByStatus, findByStudentIdAndStatus
    public record EnrollmentResponse(
            UUID id,
            UUID studentId,
            String studentName,
            UUID courseId,
            String courseTitle,
            String status,
            Instant enrolledAt
    ) implements Serializable {}
}