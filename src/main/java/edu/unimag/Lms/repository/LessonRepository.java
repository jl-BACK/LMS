package edu.unimag.Lms.repository;


import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, UUID> {

    //trae a todas las lecciones asociadas a un curso
    List<Lesson> findByCourseId(UUID courseId);

    //trae una lección de un curso por su order_index
    Optional<Lesson> findByOrderIndexAndCourse(Integer orderIndex, Course course);

    //trae las lecciones de un curso ordenadas por order_index
    List<Lesson> findByCourseOrderByOrderIndex(Course course);


}
