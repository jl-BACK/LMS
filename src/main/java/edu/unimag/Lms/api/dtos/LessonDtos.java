package edu.unimag.Lms.api.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.UUID;

public class LessonDtos {

    // usado en: save()
    public record LessonCreateRequest(
            @NotNull(message = "Course ID is required") UUID courseId,
            @NotBlank(message = "Title is required") String title,
            @NotNull(message = "Order index is required") @Min(1) int orderIndex
    ) implements Serializable {}

    // usado en: save() para actualizar
    public record LessonUpdateRequest(
            @NotBlank(message = "Title is required") String title,
            @NotNull(message = "Order index is required") @Min(1) int orderIndex
    ) implements Serializable {}

    // usado en: findByCourseId, findByOrderIndexAndCourse, findByCourseOrderByOrderIndex
    public record LessonResponse(
            UUID id,
            UUID courseId,
            String courseTitle,
            String title,
            int orderIndex
    ) implements Serializable {}
}