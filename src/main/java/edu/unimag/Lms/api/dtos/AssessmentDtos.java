package edu.unimag.Lms.api.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public class AssessmentDtos {

    public record AssessmentCreateRequest(
            @NotNull(message = "Student ID is required") UUID studentId,
            @NotNull(message = "Course ID is required") UUID courseId,
            @NotBlank(message = "Type is required") String type,
            @Min(0) int score
    ) implements Serializable {}

    public record AssessmentUpdateRequest(
            @NotBlank(message = "Type is required") String type,
            @Min(0) int score
    ) implements Serializable {}

    public record AssessmentResponse(
            UUID id,
            UUID studentId,
            String studentName,
            UUID courseId,
            String courseTitle,
            String type,
            int score,
            Instant takenAt
    ) implements Serializable {}
}