package edu.unimag.Lms.service.impl;

import edu.unimag.Lms.api.dtos.InstructorProfileDtos;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.entities.InstructorProfile;
import edu.unimag.Lms.repository.InstructorProfileRepository;
import edu.unimag.Lms.repository.InstructorRepository;
import edu.unimag.Lms.service.InstructorProfileService;
import edu.unimag.Lms.service.mapper.InstructorProfileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class InstructorProfileServiceImpl implements InstructorProfileService {

    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorRepository instructorRepository;
    private final InstructorProfileMapper instructorProfileMapper;

    @Override
    public InstructorProfileDtos.InstructorProfileResponse create(InstructorProfileDtos.InstructorProfileCreateRequest request) {
        Instructor instructor = instructorRepository.findById(request.instructorId())
                .orElseThrow(() -> new RuntimeException("Instructor not found with id: " + request.instructorId()));

        InstructorProfile profile = instructorProfileMapper.toEntity(request);
        profile.setInstructor(instructor);

        return instructorProfileMapper.toResponse(instructorProfileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorProfileDtos.InstructorProfileResponse getById(UUID id) {
        return instructorProfileRepository.findById(id)
                .map(instructorProfileMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("InstructorProfile not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorProfileDtos.InstructorProfileResponse> getAll() {
        return instructorProfileRepository.findAll()
                .stream()
                .map(instructorProfileMapper::toResponse)
                .toList();
    }

    @Override
    public InstructorProfileDtos.InstructorProfileResponse update(UUID id, InstructorProfileDtos.InstructorProfileUpdateRequest request) {
        InstructorProfile profile = instructorProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("InstructorProfile not found with id: " + id));

        instructorProfileMapper.updateEntity(request, profile);

        return instructorProfileMapper.toResponse(instructorProfileRepository.save(profile));
    }

    @Override
    public void delete(UUID id) {
        if (!instructorProfileRepository.existsById(id)) {
            throw new RuntimeException("InstructorProfile not found with id: " + id);
        }
        instructorProfileRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorProfileDtos.InstructorProfileResponse getByInstructorId(UUID instructorId) {
        return instructorProfileRepository.findByInstructorId(instructorId)
                .map(instructorProfileMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("InstructorProfile not found for instructor id: " + instructorId));
    }
}