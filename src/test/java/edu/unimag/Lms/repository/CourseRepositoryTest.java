package edu.unimag.Lms.repository;

import edu.unimag.Lms.entities.Course;
import edu.unimag.Lms.entities.Instructor;
import edu.unimag.Lms.entities.Lesson;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

class CourseRepositoryTest extends AbstractIntegrationDBTest {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonRepository lessonRepository;


    @Autowired
    private InstructorRepository instructorRepository;

    @BeforeEach
    void clean(){
        lessonRepository.deleteAll();
        courseRepository.deleteAll();
        instructorRepository.deleteAll();

    }

    private Instructor createInstructor(){
        Instructor instructor = Instructor.builder()
                .fullName("brian")
                .email("instructor" + UUID.randomUUID() + "@test.com")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        return instructorRepository.save(instructor);
    }

    private Course createCourse(Instructor instructor){
        Course course = Course.builder()
                .instructor(instructor)
                .title("course title" + UUID.randomUUID())
                .status("active")
                .active(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

                return courseRepository.save(course);
    }

    private Lesson createLesson(Course course){
        Lesson lesson = Lesson.builder()
                .course(course)
                .title("lesson" + UUID.randomUUID())
                .orderIndex(1)
                .build();

        Lesson saved = lessonRepository.save(lesson);
        course.addLesson(saved);
        return saved;
    }

    @Test
    void shouldFindByInstructorId(){

        //arrange
        Instructor instructor = createInstructor();
        Course course1 = createCourse(instructor);
        Course course2 = createCourse(instructor);

        //act
        List<Course> courses = courseRepository.findByInstructorId(instructor.getId());

        //assert
        assertThat(courses).hasSize(2);
        assertThat(courses).extracting("id").containsExactlyInAnyOrder(course1.getId(), course2.getId());

    }

    @Test
    void shouldFindByInstructorIdAndActive(){
        Instructor instructor = createInstructor();
        Course course1 = createCourse(instructor);
        Course course2 = createCourse(instructor);

        course1.setActive(false);
        courseRepository.save(course1);

        course2.setActive(true);
        courseRepository.save(course2);

        List<Course> courses = courseRepository.findByInstructorIdAndActive(instructor.getId(), true);

        assertThat(courses).hasSize(1);
        assertThat(courses.get(0).getId()).isEqualTo(course2.getId());

    }

    @Test
    void shouldFindByInstructorIdAndStatus(){
        Instructor instructor = createInstructor();
        Course course1 = createCourse(instructor);
        Course course2 = createCourse(instructor);

        course1.setStatus("ACTIVO");
        courseRepository.save(course1);

        course2.setStatus("INACTIVO");
        courseRepository.save(course2);

        List<Course> courses = courseRepository.findByInstructorIdAndStatus(instructor.getId(), "ACTIVO");

        assertThat(courses).hasSize(1);
        assertThat(courses.get(0).getId()).isEqualTo(course1.getId());

    }

    @Test
    void shouldFindByActive(){
        Instructor instructor = createInstructor();
        Course course1 = createCourse(instructor);
        Course course2 = createCourse(instructor);

        course1.setActive(false);
        courseRepository.save(course1);

        course2.setActive(true);
        courseRepository.save(course2);

        List<Course> courses = courseRepository.findByActive(true);

        assertThat(courses).hasSize(1);
        assertThat(courses.get(0).getId()).isEqualTo(course2.getId());

        }

    @Test
    void shouldFindCoursesWithLessons(){
        Instructor instructor = createInstructor();
        Course course1 = createCourse(instructor);
        Lesson lesson1 = createLesson((course1));
        Lesson lesson2 = createLesson((course1));

        var courses = courseRepository.findCourseWithLessons(course1.getId());

        assertThat(courses).isPresent();
        assertThat(courses.get().getLessons()).hasSize(2);
        assertThat(courses.get().getLessons())
                .extracting(Lesson::getId)
                .containsExactlyInAnyOrder(lesson1.getId(),lesson2.getId());

    }

    }


