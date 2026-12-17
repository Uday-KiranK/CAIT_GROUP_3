package com.cait.scems.repository;

import com.cait.scems.entity.Course;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByCourseCode(String courseCode);

    boolean existsByCourseCode(String courseCode);

    List<Course> findByInstructorId(Long instructorId);

    List<Course> findByTitleContainingIgnoreCaseOrCourseCodeContainingIgnoreCase(String title, String courseCode);

    long countByInstructorId(Long instructorId);
}
