package edu.unimag.Lms.repository;


import edu.unimag.Lms.entities.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.JpqlQueryBuilder;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {

    //encuentra los assessment relacionados con un estudiante
    List<Assessment> findByStudentId(UUID studentId);

    //encuentra los assessment relacionados con un curso
    List<Assessment> findByCourseId(UUID courseId);

    //encuentra los assessment por tipo
    List<Assessment> findByType(String type);

    //JPQL

    //retorna los exámenes con nota maxima
    @Query("SELECT a FROM Assessment a WHERE a.score = 10")
    List<Assessment> findHighScores();

    //retorna el puntaje más alto de un estudiante
    @Query("SELECT a FROM Assessment a WHERE a.student.id = :studentId  ORDER BY a.score DESC")
    List<Assessment> findByStudentHighScore(@Param("studentId") UUID studentId);









}
