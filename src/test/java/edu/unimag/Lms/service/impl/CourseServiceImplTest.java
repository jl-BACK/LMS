package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.CourseDtos;
import edu.unimag.Lms.api.dtos.LessonDtos;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.repository.CourseRepository;
import edu.unimag.Lms.repository.InstructorRepository;
import edu.unimag.Lms.service.mapper.CourseMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private InstructorRepository instructorRepository;
    @Mock
    private CourseMapper courseMapper;

    @InjectMocks
    private CourseServiceImpl courseService;

    // ─── create ───────────────────────────────────────────────────────────────

    @Test
    void create_shouldSaveAndReturnResponse() {
        UUID instructorId = UUID.randomUUID();
        CourseDtos.CourseCreateRequest request = new CourseDtos.CourseCreateRequest(
                instructorId, "Spring Boot", "ACTIVE"
        );

        Instructor instructor = Instructor.builder().id(instructorId).fullName("Jane Doe").build();
        Course course = Course.builder().title("Spring Boot").status("ACTIVE").build();
        Course saved = Course.builder().id(UUID.randomUUID()).title("Spring Boot").status("ACTIVE")
                .instructor(instructor).active(true).createdAt(Instant.now()).updatedAt(Instant.now()).build();
        CourseDtos.CourseResponse response = new CourseDtos.CourseResponse(
                saved.getId(), "Spring Boot", "ACTIVE", true, instructorId, "Jane Doe",
                saved.getCreatedAt(), saved.getUpdatedAt()
        );

        when(instructorRepository.findById(instructorId)).thenReturn(Optional.of(instructor));
        when(courseMapper.toEntity(request)).thenReturn(course);
        when(courseRepository.save(course)).thenReturn(saved);
        when(courseMapper.toResponse(saved)).thenReturn(response);

        CourseDtos.CourseResponse result = courseService.create(request);

        assertThat(result).isEqualTo(response);
        verify(courseRepository).save(course);
    }

    @Test
    void create_whenInstructorNotFound_shouldThrowException() {
        UUID instructorId = UUID.randomUUID();
        CourseDtos.CourseCreateRequest request = new CourseDtos.CourseCreateRequest(
                instructorId, "Spring Boot", "ACTIVE"
        );

        when(instructorRepository.findById(instructorId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Instructor not found");

        verify(courseRepository, never()).save(any());
    }

    // ─── getById ──────────────────────────────────────────────────────────────

    @Test
    void getById_shouldReturnResponse() {
        UUID id = UUID.randomUUID();
        Course course = Course.builder().id(id).title("Spring Boot").build();
        CourseDtos.CourseResponse response = new CourseDtos.CourseResponse(
                id, "Spring Boot", "ACTIVE", true, null, null, Instant.now(), Instant.now()
        );

        when(courseRepository.findById(id)).thenReturn(Optional.of(course));
        when(courseMapper.toResponse(course)).thenReturn(response);

        CourseDtos.CourseResponse result = courseService.getById(id);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getById_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(courseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getById(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Course not found");
    }

    // ─── getAll ───────────────────────────────────────────────────────────────

    @Test
    void getAll_shouldReturnAllResponses() {
        Course c1 = Course.builder().id(UUID.randomUUID()).title("Spring Boot").build();
        Course c2 = Course.builder().id(UUID.randomUUID()).title("Docker").build();
        CourseDtos.CourseResponse r1 = new CourseDtos.CourseResponse(
                c1.getId(), "Spring Boot", "ACTIVE", true, null, null, Instant.now(), Instant.now()
        );
        CourseDtos.CourseResponse r2 = new CourseDtos.CourseResponse(
                c2.getId(), "Docker", "ACTIVE", true, null, null, Instant.now(), Instant.now()
        );

        when(courseRepository.findAll()).thenReturn(List.of(c1, c2));
        when(courseMapper.toResponse(c1)).thenReturn(r1);
        when(courseMapper.toResponse(c2)).thenReturn(r2);

        List<CourseDtos.CourseResponse> result = courseService.getAll();

        assertThat(result).hasSize(2).containsExactly(r1, r2);
    }

    // ─── update ───────────────────────────────────────────────────────────────

    @Test
    void update_shouldUpdateAndReturnResponse() {
        UUID id = UUID.randomUUID();
        Course course = Course.builder().id(id).title("Old Title").status("DRAFT").active(false).build();
        CourseDtos.CourseUpdateRequest request = new CourseDtos.CourseUpdateRequest("New Title", "ACTIVE", true);
        CourseDtos.CourseResponse response = new CourseDtos.CourseResponse(
                id, "New Title", "ACTIVE", true, null, null, Instant.now(), Instant.now()
        );

        when(courseRepository.findById(id)).thenReturn(Optional.of(course));
        when(courseRepository.save(course)).thenReturn(course);
        when(courseMapper.toResponse(course)).thenReturn(response);

        CourseDtos.CourseResponse result = courseService.update(id, request);

        assertThat(result).isEqualTo(response);
        verify(courseMapper).updateEntity(request, course);
    }

    @Test
    void update_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        CourseDtos.CourseUpdateRequest request = new CourseDtos.CourseUpdateRequest("New Title", "ACTIVE", true);

        when(courseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.update(id, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Course not found");
    }

    // ─── delete ───────────────────────────────────────────────────────────────

    @Test
    void delete_shouldDeleteSuccessfully() {
        UUID id = UUID.randomUUID();
        when(courseRepository.existsById(id)).thenReturn(true);

        courseService.delete(id);

        verify(courseRepository).deleteById(id);
    }

    @Test
    void delete_whenNotFound_shouldThrowException() {
        UUID id = UUID.randomUUID();
        when(courseRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> courseService.delete(id))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Course not found");

        verify(courseRepository, never()).deleteById(any());
    }

    // ─── getByInstructorId ────────────────────────────────────────────────────

    @Test
    void getByInstructorId_shouldReturnList() {
        UUID instructorId = UUID.randomUUID();
        Course course = Course.builder().id(UUID.randomUUID()).title("Spring Boot").build();
        CourseDtos.CourseResponse response = new CourseDtos.CourseResponse(
                course.getId(), "Spring Boot", "ACTIVE", true, instructorId, null, Instant.now(), Instant.now()
        );

        when(courseRepository.findByInstructorId(instructorId)).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(response);

        List<CourseDtos.CourseResponse> result = courseService.getByInstructorId(instructorId);

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getByInstructorIdAndActive ───────────────────────────────────────────

    @Test
    void getByInstructorIdAndActive_shouldReturnList() {
        UUID instructorId = UUID.randomUUID();
        Course course = Course.builder().id(UUID.randomUUID()).title("Spring Boot").active(true).build();
        CourseDtos.CourseResponse response = new CourseDtos.CourseResponse(
                course.getId(), "Spring Boot", "ACTIVE", true, instructorId, null, Instant.now(), Instant.now()
        );

        when(courseRepository.findByInstructorIdAndActive(instructorId, true)).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(response);

        List<CourseDtos.CourseResponse> result = courseService.getByInstructorIdAndActive(instructorId, true);

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getByInstructorIdAndStatus ───────────────────────────────────────────

    @Test
    void getByInstructorIdAndStatus_shouldReturnList() {
        UUID instructorId = UUID.randomUUID();
        Course course = Course.builder().id(UUID.randomUUID()).title("Spring Boot").status("ACTIVE").build();
        CourseDtos.CourseResponse response = new CourseDtos.CourseResponse(
                course.getId(), "Spring Boot", "ACTIVE", true, instructorId, null, Instant.now(), Instant.now()
        );

        when(courseRepository.findByInstructorIdAndStatus(instructorId, "ACTIVE")).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(response);

        List<CourseDtos.CourseResponse> result = courseService.getByInstructorIdAndStatus(instructorId, "ACTIVE");

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getByActive ──────────────────────────────────────────────────────────

    @Test
    void getByActive_shouldReturnList() {
        Course course = Course.builder().id(UUID.randomUUID()).title("Spring Boot").active(true).build();
        CourseDtos.CourseResponse response = new CourseDtos.CourseResponse(
                course.getId(), "Spring Boot", "ACTIVE", true, null, null, Instant.now(), Instant.now()
        );

        when(courseRepository.findByActive(true)).thenReturn(List.of(course));
        when(courseMapper.toResponse(course)).thenReturn(response);

        List<CourseDtos.CourseResponse> result = courseService.getByActive(true);

        assertThat(result).hasSize(1).containsExactly(response);
    }

    // ─── getCourseWithLessons ─────────────────────────────────────────────────

    @Test
    void getCourseWithLessons_shouldReturnWithLessonsResponse() {
        UUID courseId = UUID.randomUUID();
        Course course = Course.builder().id(courseId).title("Spring Boot").build();
        CourseDtos.CourseWithLessonsResponse response = new CourseDtos.CourseWithLessonsResponse(
                courseId, "Spring Boot", "ACTIVE", true, null, null, Instant.now(), Instant.now(),
                Set.of(new LessonDtos.LessonResponse(UUID.randomUUID(), courseId, "Spring Boot", "Intro", 1))
        );

        when(courseRepository.findCourseWithLessons(courseId)).thenReturn(Optional.of(course));
        when(courseMapper.toWithLessonsResponse(course)).thenReturn(response);

        CourseDtos.CourseWithLessonsResponse result = courseService.getCourseWithLessons(courseId);

        assertThat(result).isEqualTo(response);
        assertThat(result.lessons()).hasSize(1);
    }

    @Test
    void getCourseWithLessons_whenNotFound_shouldThrowException() {
        UUID courseId = UUID.randomUUID();
        when(courseRepository.findCourseWithLessons(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getCourseWithLessons(courseId))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Course not found");
    }
}