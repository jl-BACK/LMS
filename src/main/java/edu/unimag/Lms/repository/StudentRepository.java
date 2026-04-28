package edu.unimag.Lms.repository;

import edu.unimag.Lms.entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentRepository extends JpaRepository<Student, UUID> {

    //trae a un estudiante por su nombre
    Optional<Student> findByFullName(String fullName);

    //trae a todos los estudiantes pertenecientes a un curso
    @Query("SELECT s FROM Student s JOIN s.enrollments e JOIN e.course c WHERE c.id = :courseId")
    List<Student> findByCourseId(@Param("courseId") UUID courseId);

}
