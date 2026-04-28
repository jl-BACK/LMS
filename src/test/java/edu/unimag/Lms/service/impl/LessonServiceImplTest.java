package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.LessonDtos;
import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Lesson;
import edu.unimag.Lms.repository.CourseRepository;
import edu.unimag.Lms.repository.LessonRepository;
import edu.unimag.Lms.service.mapper.LessonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LessonServiceImplTest {

    @Mock private LessonRepository lessonRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private LessonMapper lessonMapper;

    @InjectMocks private LessonServiceImpl lessonService;

    private UUID courseId;
    private UUID lessonId;
    private Course course;
    private Lesson lesson;
    private LessonDtos.LessonResponse lessonResponse;

    @BeforeEach
    void setUp() {
        courseId = UUID.randomUUID();
        lessonId = UUID.randomUUID();
        course = new Course();
        lesson = new Lesson();
        lessonResponse = new LessonDtos.LessonResponse(lessonId, courseId, "Course Title", "Test Title", 1);
    }

    @Test
    void create_ShouldCreateLessonWhenCourseExists() {
        // Arrange
        LessonDtos.LessonCreateRequest request = new LessonDtos.LessonCreateRequest(courseId, "Test Title", 1);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(lessonMapper.toEntity(request)).thenReturn(lesson);
        when(lessonRepository.save(any(Lesson.class))).thenReturn(lesson);
        when(lessonMapper.toResponse(lesson)).thenReturn(lessonResponse);

        // Act
        LessonDtos.LessonResponse result = lessonService.create(request);

        // Assert
        assertNotNull(result);
        assertEquals(lessonResponse, result);
        verify(courseRepository).findById(courseId);
        verify(lessonMapper).toEntity(request);
        verify(lessonRepository).save(argThat(l -> l.getCourse().equals(course)));
        verify(lessonMapper).toResponse(lesson);
    }

    @Test
    void create_ShouldThrowExceptionWhenCourseNotExists() {
        // Arrange
        LessonDtos.LessonCreateRequest request = new LessonDtos.LessonCreateRequest(courseId, "Test Title", 1);
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lessonService.create(request));
        assertTrue(exception.getMessage().contains("Course not found"));
        verify(courseRepository).findById(courseId);
        verifyNoInteractions(lessonRepository, lessonMapper);
    }

    @Test
    void getById_ShouldReturnLessonWhenExists() {
        // Arrange
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(lessonMapper.toResponse(lesson)).thenReturn(lessonResponse);

        // Act
        LessonDtos.LessonResponse result = lessonService.getById(lessonId);

        // Assert
        assertEquals(lessonResponse, result);
        verify(lessonRepository).findById(lessonId);
        verify(lessonMapper).toResponse(lesson);
    }

    @Test
    void getById_ShouldThrowExceptionWhenNotExists() {
        // Arrange
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lessonService.getById(lessonId));
        assertTrue(exception.getMessage().contains("Lesson not found"));
        verify(lessonRepository).findById(lessonId);
    }

    @Test
    void getAll_ShouldReturnAllLessons() {
        // Arrange
        List<Lesson> lessons = List.of(lesson);
        List<LessonDtos.LessonResponse> expected = List.of(lessonResponse);

        when(lessonRepository.findAll()).thenReturn(lessons);
        when(lessonMapper.toResponse(lesson)).thenReturn(lessonResponse);

        // Act
        List<LessonDtos.LessonResponse> result = lessonService.getAll();

        // Assert
        assertEquals(1, result.size());
        assertEquals(expected, result);
        verify(lessonRepository).findAll();
        verify(lessonMapper, times(1)).toResponse(lesson);
    }

    @Test
    void update_ShouldUpdateLessonWhenExists() {
        // Arrange
        LessonDtos.LessonUpdateRequest request = new LessonDtos.LessonUpdateRequest("Updated Title", 2);
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(lessonRepository.save(lesson)).thenReturn(lesson);
        when(lessonMapper.toResponse(lesson)).thenReturn(lessonResponse);

        // Act
        LessonDtos.LessonResponse result = lessonService.update(lessonId, request);

        // Assert
        assertEquals(lessonResponse, result);
        verify(lessonRepository).findById(lessonId);
        verify(lessonMapper).updateEntity(request, lesson);
        verify(lessonRepository).save(lesson);
    }

    @Test
    void update_ShouldThrowExceptionWhenLessonNotExists() {
        // Arrange
        LessonDtos.LessonUpdateRequest request = new LessonDtos.LessonUpdateRequest("Updated Title", 2);
        when(lessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lessonService.update(lessonId, request));
        assertTrue(exception.getMessage().contains("Lesson not found"));
        verify(lessonRepository).findById(lessonId);
        verifyNoInteractions(lessonMapper, courseRepository);
    }

    @Test
    void delete_ShouldDeleteLessonWhenExists() {
        // Arrange
        when(lessonRepository.existsById(lessonId)).thenReturn(true);

        // Act
        lessonService.delete(lessonId);

        // Assert
        verify(lessonRepository).existsById(lessonId);
        verify(lessonRepository).deleteById(lessonId);
    }

    @Test
    void delete_ShouldThrowExceptionWhenNotExists() {
        // Arrange
        when(lessonRepository.existsById(lessonId)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lessonService.delete(lessonId));
        assertTrue(exception.getMessage().contains("Lesson not found"));
        verify(lessonRepository).existsById(lessonId);
        verify(lessonRepository, never()).deleteById(any());
    }

    @Test
    void getByCourseId_ShouldReturnLessonsByCourse() {
        // Arrange
        List<Lesson> lessons = List.of(lesson);
        List<LessonDtos.LessonResponse> expected = List.of(lessonResponse);

        when(lessonRepository.findByCourseId(courseId)).thenReturn(lessons);
        when(lessonMapper.toResponse(lesson)).thenReturn(lessonResponse);

        // Act
        List<LessonDtos.LessonResponse> result = lessonService.getByCourseId(courseId);

        // Assert
        assertEquals(expected, result);
        verify(lessonRepository).findByCourseId(courseId);
    }

    @Test
    void getByOrderIndexAndCourseId_ShouldReturnLessonWhenExists() {
        // Arrange
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(lessonRepository.findByOrderIndexAndCourse(1, course)).thenReturn(Optional.of(lesson));
        when(lessonMapper.toResponse(lesson)).thenReturn(lessonResponse);

        // Act
        LessonDtos.LessonResponse result = lessonService.getByOrderIndexAndCourseId(1, courseId);

        // Assert
        assertEquals(lessonResponse, result);
        verify(courseRepository).findById(courseId);
        verify(lessonRepository).findByOrderIndexAndCourse(1, course);
    }

    @Test
    void getByOrderIndexAndCourseId_ShouldThrowExceptionWhenCourseNotExists() {
        // Arrange
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lessonService.getByOrderIndexAndCourseId(1, courseId));
        assertTrue(exception.getMessage().contains("Course not found"));
    }

    @Test
    void getByCourseOrderByOrderIndex_ShouldReturnOrderedLessons() {
        // Arrange
        List<Lesson> lessons = List.of(lesson);
        List<LessonDtos.LessonResponse> expected = List.of(lessonResponse);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(lessonRepository.findByCourseOrderByOrderIndex(course)).thenReturn(lessons);
        when(lessonMapper.toResponse(lesson)).thenReturn(lessonResponse);

        // Act
        List<LessonDtos.LessonResponse> result = lessonService.getByCourseOrderByOrderIndex(courseId);

        // Assert
        assertEquals(expected, result);
        verify(courseRepository).findById(courseId);
        verify(lessonRepository).findByCourseOrderByOrderIndex(course);
    }
}