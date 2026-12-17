package com.cait.scems.repository;

import com.cait.scems.entity.Instructor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstructorRepository extends JpaRepository<Instructor, Long> {

    Optional<Instructor> findByUserId(Long userId);

    Optional<Instructor> findByUserUsername(String username);

    List<Instructor> findByDepartmentIgnoreCase(String department);
}
