package edu.unimag.Lms.repository;


import edu.unimag.Lms.entities.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {

    //ORM

    //trae los cursos matriculados de un estudiante
    List<Enrollment> findByStudentId(UUID studentId);

    //trae los cursos asociados a un estado
    List<Enrollment> findByStatus(String status);

    //trae los cursos matriculados por un estudiante con un determinado estado
    List<Enrollment> findByStudentIdAndStatus(UUID studentId, String status);
}
