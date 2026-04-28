package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.InstructorDtos;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.repository.InstructorRepository;
import edu.unimag.Lms.service.InstructorService;
import edu.unimag.Lms.service.mapper.InstructorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class InstructorServiceImpl implements InstructorService {

    private final InstructorRepository instructorRepository;
    private final InstructorMapper instructorMapper;

    @Override
    public InstructorDtos.InstructorResponse create(InstructorDtos.InstructorCreateRequest request) {
        Instructor instructor = instructorMapper.toEntity(request);
        instructor.setCreatedAt(Instant.now());
        instructor.setUpdatedAt(Instant.now());

        return instructorMapper.toResponse(instructorRepository.save(instructor));
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorDtos.InstructorResponse getById(UUID id) {
        return instructorRepository.findById(id)
                .map(instructorMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Instructor not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorDtos.InstructorResponse> getAll() {
        return instructorRepository.findAll()
                .stream()
                .map(instructorMapper::toResponse)
                .toList();
    }

    @Override
    public InstructorDtos.InstructorResponse update(UUID id, InstructorDtos.InstructorUpdateRequest request) {
        Instructor instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Instructor not found with id: " + id));

        instructorMapper.updateEntity(request, instructor);
        instructor.setUpdatedAt(Instant.now());

        return instructorMapper.toResponse(instructorRepository.save(instructor));
    }

    @Override
    public void delete(UUID id) {
        if (!instructorRepository.existsById(id)) {
            throw new RuntimeException("Instructor not found with id: " + id);
        }
        instructorRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorDtos.InstructorWithProfileResponse getWithProfile(UUID id) {
        return instructorRepository.findById(id)
                .map(instructorMapper::toWithProfileResponse)
                .orElseThrow(() -> new RuntimeException("Instructor not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorDtos.InstructorResponse> getInstructorsWithACourse() {
        return instructorRepository.findInstructorsWithACourse()
                .stream()
                .map(instructorMapper::toResponse)
                .toList();
    }
}