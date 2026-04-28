package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.CourseDtos;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.entities.Lesson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {CourseMapperImpl.class, LessonMapperImpl.class})
class CourseMapperTest {

    @Autowired
    private CourseMapper courseMapper;

    // ─── toResponse ───────────────────────────────────────────────────────────

    @Test
    void toResponse_shouldMapAllFields() {
        Instructor instructor = Instructor.builder()
                .id(UUID.randomUUID())
                .fullName("Jane Doe")
                .build();

        Course course = Course.builder()
                .id(UUID.randomUUID())
                .title("Spring Boot")
                .status("ACTIVE")
                .active(true)
                .instructor(instructor)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        CourseDtos.CourseResponse response = courseMapper.toResponse(course);

        assertThat(response.id()).isEqualTo(course.getId());
        assertThat(response.title()).isEqualTo(course.getTitle());
        assertThat(response.status()).isEqualTo(course.getStatus());
        assertThat(response.active()).isEqualTo(course.getActive());
        assertThat(response.instructorId()).isEqualTo(instructor.getId());
        assertThat(response.instructorName()).isEqualTo(instructor.getFullName());
        assertThat(response.createdAt()).isEqualTo(course.getCreatedAt());
        assertThat(response.updatedAt()).isEqualTo(course.getUpdatedAt());
    }

    @Test
    void toResponse_whenInstructorIsNull_shouldReturnNullInstructorFields() {
        Course course = Course.builder()
                .id(UUID.randomUUID())
                .title("Spring Boot")
                .status("ACTIVE")
                .active(true)
                .instructor(null)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        CourseDtos.CourseResponse response = courseMapper.toResponse(course);

        assertThat(response.instructorId()).isNull();
        assertThat(response.instructorName()).isNull();
    }

    // ─── toWithLessonsResponse ────────────────────────────────────────────────

    @Test
    void toWithLessonsResponse_shouldMapLessons() {
        Instructor instructor = Instructor.builder()
                .id(UUID.randomUUID())
                .fullName("Jane Doe")
                .build();

        Course course = Course.builder()
                .id(UUID.randomUUID())
                .title("Spring Boot")
                .status("ACTIVE")
                .active(true)
                .instructor(instructor)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        Lesson lesson = Lesson.builder()
                .id(UUID.randomUUID())
                .title("Intro")
                .orderIndex(1)
                .course(course)
                .build();

        course.addLesson(lesson);

        CourseDtos.CourseWithLessonsResponse response = courseMapper.toWithLessonsResponse(course);

        assertThat(response.lessons()).hasSize(1);
        assertThat(response.lessons().iterator().next().title()).isEqualTo("Intro");
    }

    // ─── toEntity ─────────────────────────────────────────────────────────────

    @Test
    void toEntity_shouldMapTitleAndStatus() {
        CourseDtos.CourseCreateRequest request = new CourseDtos.CourseCreateRequest(
                UUID.randomUUID(),
                "Spring Boot",
                "ACTIVE"
        );

        Course course = courseMapper.toEntity(request);

        assertThat(course.getTitle()).isEqualTo(request.title());
        assertThat(course.getStatus()).isEqualTo(request.status());
    }

    @Test
    void toEntity_shouldIgnoreIdInstructorLessonsEnrollmentsAssessmentsTimestamps() {
        CourseDtos.CourseCreateRequest request = new CourseDtos.CourseCreateRequest(
                UUID.randomUUID(),
                "Spring Boot",
                "ACTIVE"
        );

        Course course = courseMapper.toEntity(request);

        assertThat(course.getId()).isNull();
        assertThat(course.getInstructor()).isNull();
        assertThat(course.getCreatedAt()).isNull();
        assertThat(course.getUpdatedAt()).isNull();
        assertThat(course.getActive()).isNull();
    }

    // ─── updateEntity ─────────────────────────────────────────────────────────

    @Test
    void updateEntity_shouldUpdateTitleStatusAndActive() {
        Course course = Course.builder()
                .id(UUID.randomUUID())
                .title("Old Title")
                .status("DRAFT")
                .active(false)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        CourseDtos.CourseUpdateRequest request = new CourseDtos.CourseUpdateRequest(
                "New Title",
                "ACTIVE",
                true
        );

        courseMapper.updateEntity(request, course);

        assertThat(course.getTitle()).isEqualTo("New Title");
        assertThat(course.getStatus()).isEqualTo("ACTIVE");
        assertThat(course.getActive()).isTrue();
    }

    @Test
    void updateEntity_shouldNotModifyIdOrTimestamps() {
        UUID originalId = UUID.randomUUID();
        Instant originalCreatedAt = Instant.now();

        Course course = Course.builder()
                .id(originalId)
                .title("Old Title")
                .status("DRAFT")
                .active(false)
                .createdAt(originalCreatedAt)
                .updatedAt(Instant.now())
                .build();

        CourseDtos.CourseUpdateRequest request = new CourseDtos.CourseUpdateRequest(
                "New Title",
                "ACTIVE",
                true
        );

        courseMapper.updateEntity(request, course);

        assertThat(course.getId()).isEqualTo(originalId);
        assertThat(course.getCreatedAt()).isEqualTo(originalCreatedAt);
    }
}