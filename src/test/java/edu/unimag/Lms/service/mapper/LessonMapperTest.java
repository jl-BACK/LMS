package edu.unimag.Lms.service.mapper;

import edu.unimag.Lms.api.dtos.LessonDtos;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Lesson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {LessonMapperImpl.class})
class LessonMapperTest {

    @Autowired
    private LessonMapper lessonMapper;

    // ─── toResponse ───────────────────────────────────────────────────────────

    @Test
    void toResponse_shouldMapAllFields() {
        Course course = Course.builder()
                .id(UUID.randomUUID())
                .title("Spring Boot")
                .build();

        Lesson lesson = Lesson.builder()
                .id(UUID.randomUUID())
                .course(course)
                .title("Intro to Spring")
                .orderIndex(1)
                .build();

        LessonDtos.LessonResponse response = lessonMapper.toResponse(lesson);

        assertThat(response.id()).isEqualTo(lesson.getId());
        assertThat(response.courseId()).isEqualTo(course.getId());
        assertThat(response.courseTitle()).isEqualTo(course.getTitle());
        assertThat(response.title()).isEqualTo(lesson.getTitle());
        assertThat(response.orderIndex()).isEqualTo(lesson.getOrderIndex());
    }

    @Test
    void toResponse_whenCourseIsNull_shouldReturnNullCourseFields() {
        Lesson lesson = Lesson.builder()
                .id(UUID.randomUUID())
                .course(null)
                .title("Intro to Spring")
                .orderIndex(1)
                .build();

        LessonDtos.LessonResponse response = lessonMapper.toResponse(lesson);

        assertThat(response.courseId()).isNull();
        assertThat(response.courseTitle()).isNull();
    }

    // ─── toEntity ─────────────────────────────────────────────────────────────

    @Test
    void toEntity_shouldMapTitleAndOrderIndex() {
        LessonDtos.LessonCreateRequest request = new LessonDtos.LessonCreateRequest(
                UUID.randomUUID(),
                "Intro to Spring",
                1
        );

        Lesson lesson = lessonMapper.toEntity(request);

        assertThat(lesson.getTitle()).isEqualTo(request.title());
        assertThat(lesson.getOrderIndex()).isEqualTo(request.orderIndex());
    }

    @Test
    void toEntity_shouldIgnoreIdAndCourse() {
        LessonDtos.LessonCreateRequest request = new LessonDtos.LessonCreateRequest(
                UUID.randomUUID(),
                "Intro to Spring",
                1
        );

        Lesson lesson = lessonMapper.toEntity(request);

        assertThat(lesson.getId()).isNull();
        assertThat(lesson.getCourse()).isNull();
    }

    // ─── updateEntity ─────────────────────────────────────────────────────────

    @Test
    void updateEntity_shouldUpdateTitleAndOrderIndex() {
        Lesson lesson = Lesson.builder()
                .id(UUID.randomUUID())
                .title("Old Title")
                .orderIndex(1)
                .build();

        LessonDtos.LessonUpdateRequest request = new LessonDtos.LessonUpdateRequest(
                "New Title",
                2
        );

        lessonMapper.updateEntity(request, lesson);

        assertThat(lesson.getTitle()).isEqualTo("New Title");
        assertThat(lesson.getOrderIndex()).isEqualTo(2);
    }

    @Test
    void updateEntity_shouldNotModifyIdOrCourse() {
        UUID originalId = UUID.randomUUID();
        Course course = Course.builder()
                .id(UUID.randomUUID())
                .title("Spring Boot")
                .build();

        Lesson lesson = Lesson.builder()
                .id(originalId)
                .course(course)
                .title("Old Title")
                .orderIndex(1)
                .build();

        LessonDtos.LessonUpdateRequest request = new LessonDtos.LessonUpdateRequest(
                "New Title",
                2
        );

        lessonMapper.updateEntity(request, lesson);

        assertThat(lesson.getId()).isEqualTo(originalId);
        assertThat(lesson.getCourse()).isEqualTo(course);
    }
}