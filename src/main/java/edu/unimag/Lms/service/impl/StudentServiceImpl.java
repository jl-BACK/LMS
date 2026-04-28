package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.StudentDtos;
import edu.unimag.Lms.entities.Student;
import edu.unimag.Lms.repository.StudentRepository;
import edu.unimag.Lms.service.StudentService;
import edu.unimag.Lms.service.mapper.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    @Override
    public StudentDtos.StudentResponse create(StudentDtos.StudentCreateRequest request) {
        Student student = studentMapper.toEntity(request);
        student.setCreatedAt(Instant.now());
        student.setUpdatedAt(Instant.now());

        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDtos.StudentResponse getById(UUID id) {
        return studentRepository.findById(id)
                .map(studentMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDtos.StudentResponse> getAll() {
        return studentRepository.findAll()
                .stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    @Override
    public StudentDtos.StudentResponse update(UUID id, StudentDtos.StudentUpdateRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));

        studentMapper.updateEntity(request, student);
        student.setUpdatedAt(Instant.now());

        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    public void delete(UUID id) {
        if (!studentRepository.existsById(id)) {
            throw new RuntimeException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDtos.StudentResponse getByFullName(String fullName) {
        return studentRepository.findByFullName(fullName)
                .map(studentMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Student not found with name: " + fullName));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDtos.StudentResponse> getByCourseId(UUID courseId) {
        return studentRepository.findByCourseId(courseId)
                .stream()
                .map(studentMapper::toResponse)
                .toList();
    }
}