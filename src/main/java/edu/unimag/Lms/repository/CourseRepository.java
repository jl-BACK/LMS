package edu.unimag.Lms.repository;


import edu.unimag.Lms.entities.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourseRepository extends JpaRepository<Course, UUID> {

    //retorna los cursos asociados a un instructor
    List<Course> findByInstructorId(UUID instructorId);

    //busca cursos activos de un instructor
    List<Course> findByInstructorIdAndActive(UUID instructorId, boolean active);

    //busca cursos de un instructor con un estado
    List<Course> findByInstructorIdAndStatus(UUID instructorId, String status);

    //busca los cursos activos
    List<Course> findByActive(boolean active);

    //JPQL

    //trae el curso con sus lecciones asociadas
    @Query("SELECT c FROM Course c JOIN FETCH c.lessons WHERE c.id = :courseId")
    Optional<Course> findCourseWithLessons(@Param("courseId") UUID courseId);

}
