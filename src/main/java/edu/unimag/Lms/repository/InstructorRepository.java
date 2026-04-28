package edu.unimag.Lms.repository;


import edu.unimag.Lms.entities.Instructor;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InstructorRepository extends JpaRepository<Instructor, UUID> {

    //trae a los instructores que tengan al menos un curso
    @Query("SELECT i FROM Instructor i JOIN i.courses c")
    List<Instructor> findInstructorsWithACourse();

}
