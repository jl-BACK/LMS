package edu.unimag.Lms.api.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public class CourseDtos {

    // usado en: save()
    public record CourseCreateRequest(
            @NotNull(message = "Instructor ID is required") UUID instructorId,
            @NotBlank(message = "Title is required") String title,
            @NotBlank(message = "Status is required") String status
    ) implements Serializable {}

    // usado en: save() para actualizar
    public record CourseUpdateRequest(
            @NotBlank(message = "Title is required") String title,
            @NotBlank(message = "Status is required") String status,
            @NotNull(message = "Active is required") Boolean active
    ) implements Serializable {}

    // usado en: findByInstructorId, findByInstructorIdAndActive,
    //           findByInstructorIdAndStatus, findByActive
    public record CourseResponse(
            UUID id,
            String title,
            String status,
            Boolean active,
            UUID instructorId,
            String instructorName,
            Instant createdAt,
            Instant updatedAt
    ) implements Serializable {}

    // usado en: findCourseWithLessons
    public record CourseWithLessonsResponse(
            UUID id,
            String title,
            String status,
            Boolean active,
            UUID instructorId,
            String instructorName,
            Instant createdAt,
            Instant updatedAt,
            Set<LessonDtos.LessonResponse> lessons
        ) implements Serializable {}
}