package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.StudentDtos;
import edu.unimag.Lms.entities.Student;
import edu.unimag.Lms.repository.StudentRepository;
import edu.unimag.Lms.service.mapper.StudentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock private StudentRepository studentRepository;
    @Mock private StudentMapper studentMapper;

    @InjectMocks private StudentServiceImpl studentService;

    private UUID studentId;
    private UUID courseId;
    private Student student;
    private StudentDtos.StudentResponse studentResponse;

    @BeforeEach
    void setUp() {
        studentId = UUID.randomUUID();
        courseId = UUID.randomUUID();
        student = new Student();
        studentResponse = new StudentDtos.StudentResponse(
                studentId,
                "John Doe",
                "john@example.com",
                Instant.now(),
                Instant.now()
        );
    }

    @Test
    void create_ShouldCreateStudentSuccessfully() {
        // Arrange
        StudentDtos.StudentCreateRequest request =
                new StudentDtos.StudentCreateRequest("John Doe", "john@example.com");

        when(studentMapper.toEntity(request)).thenReturn(student);
        when(studentRepository.save(any(Student.class))).thenReturn(student);
        when(studentMapper.toResponse(student)).thenReturn(studentResponse);

        // Act
        StudentDtos.StudentResponse result = studentService.create(request);

        // Assert
        assertEquals(studentResponse, result);
        verify(studentMapper).toEntity(request);
        verify(studentRepository).save(any(Student.class));
        verify(studentMapper).toResponse(student);
    }

    @Test
    void getById_ShouldReturnStudentWhenExists() {
        // Arrange
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(studentMapper.toResponse(student)).thenReturn(studentResponse);

        // Act
        StudentDtos.StudentResponse result = studentService.getById(studentId);

        // Assert
        assertEquals(studentResponse, result);
        verify(studentRepository).findById(studentId);
    }

    @Test
    void getById_ShouldThrowExceptionWhenNotExists() {
        // Arrange
        when(studentRepository.findById(studentId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> studentService.getById(studentId));
        assertTrue(exception.getMessage().contains("Student not found"));
        verify(studentRepository).findById(studentId);
    }

    @Test
    void getAll_ShouldReturnAllStudents() {
        // Arrange
        List<Student> students = List.of(student);
        List<StudentDtos.StudentResponse> expected = List.of(studentResponse);

        when(studentRepository.findAll()).thenReturn(students);
        when(studentMapper.toResponse(student)).thenReturn(studentResponse);

        // Act
        List<StudentDtos.StudentResponse> result = studentService.getAll();

        // Assert
        assertEquals(expected, result);
        verify(studentRepository).findAll();
    }

    @Test
    void update_ShouldUpdateStudentWhenExists() {
        // Arrange
        StudentDtos.StudentUpdateRequest request =
                new StudentDtos.StudentUpdateRequest("Jane Doe", "jane@example.com");

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(studentRepository.save(student)).thenReturn(student);
        when(studentMapper.toResponse(student)).thenReturn(studentResponse);

        // Act
        StudentDtos.StudentResponse result = studentService.update(studentId, request);

        // Assert
        assertEquals(studentResponse, result);
        verify(studentRepository).findById(studentId);
        verify(studentMapper).updateEntity(request, student);
        verify(studentRepository).save(student);
    }

    @Test
    void update_ShouldThrowExceptionWhenNotExists() {
        // Arrange
        StudentDtos.StudentUpdateRequest request =
                new StudentDtos.StudentUpdateRequest("Jane Doe", "jane@example.com");
        when(studentRepository.findById(studentId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> studentService.update(studentId, request));
        assertTrue(exception.getMessage().contains("Student not found"));
    }

    @Test
    void delete_ShouldDeleteStudentWhenExists() {
        // Arrange
        when(studentRepository.existsById(studentId)).thenReturn(true);

        // Act
        studentService.delete(studentId);

        // Assert
        verify(studentRepository).existsById(studentId);
        verify(studentRepository).deleteById(studentId);
    }

    @Test
    void delete_ShouldThrowExceptionWhenNotExists() {
        // Arrange
        when(studentRepository.existsById(studentId)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> studentService.delete(studentId));
        assertTrue(exception.getMessage().contains("Student not found"));
        verify(studentRepository, never()).deleteById(any());
    }

    @Test
    void getByFullName_ShouldReturnStudentWhenExists() {
        // Arrange
        when(studentRepository.findByFullName("John Doe")).thenReturn(Optional.of(student));
        when(studentMapper.toResponse(student)).thenReturn(studentResponse);

        // Act
        StudentDtos.StudentResponse result = studentService.getByFullName("John Doe");

        // Assert
        assertEquals(studentResponse, result);
        verify(studentRepository).findByFullName("John Doe");
    }

    @Test
    void getByFullName_ShouldThrowExceptionWhenNotExists() {
        // Arrange
        when(studentRepository.findByFullName("Unknown")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> studentService.getByFullName("Unknown"));
        assertTrue(exception.getMessage().contains("Student not found"));
    }

    @Test
    void getByCourseId_ShouldReturnStudentsByCourse() {
        // Arrange
        List<Student> students = List.of(student);
        List<StudentDtos.StudentResponse> expected = List.of(studentResponse);

        when(studentRepository.findByCourseId(courseId)).thenReturn(students);
        when(studentMapper.toResponse(student)).thenReturn(studentResponse);

        // Act
        List<StudentDtos.StudentResponse> result = studentService.getByCourseId(courseId);

        // Assert
        assertEquals(expected, result);
        verify(studentRepository).findByCourseId(courseId);
    }
}