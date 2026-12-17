package com.cait.scems.repository;

import com.cait.scems.entity.Enrollment;
import com.cait.scems.entity.EnrollmentStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    List<Enrollment> findByStudentId(Long studentId);

    List<Enrollment> findByCourseId(Long courseId);

    List<Enrollment> findByCourseInstructorId(Long instructorId);

    long countByCourseIdAndStatus(Long courseId, EnrollmentStatus status);

    long countByStudentIdAndStatus(Long studentId, EnrollmentStatus status);

    boolean existsByStudentId(Long studentId);

    boolean existsByCourseId(Long courseId);
}
