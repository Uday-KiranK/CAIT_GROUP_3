package com.cait.scems.config;

import com.cait.scems.entity.Course;
import com.cait.scems.entity.Enrollment;
import com.cait.scems.entity.Instructor;
import com.cait.scems.entity.Role;
import com.cait.scems.entity.Student;
import com.cait.scems.entity.User;
import com.cait.scems.repository.CourseRepository;
import com.cait.scems.repository.EnrollmentRepository;
import com.cait.scems.repository.InstructorRepository;
import com.cait.scems.repository.StudentRepository;
import com.cait.scems.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds initial Admin, Instructor, Student, Course, and Enrollment records if the database is empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final InstructorRepository instructorRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    public DataInitializer(UserRepository userRepository,
                           InstructorRepository instructorRepository,
                           StudentRepository studentRepository,
                           CourseRepository courseRepository,
                           EnrollmentRepository enrollmentRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.instructorRepository = instructorRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled || userRepository.count() > 0) {
            return;
        }

        User adminUser = userRepository.save(new User(
                "admin",
                "admin@cait.edu",
                passwordEncoder.encode("admin123"),
                "System Administrator",
                Role.ROLE_ADMIN
        ));

        User instructorUser1 = userRepository.save(new User(
                "prof.sharma",
                "sharma@cait.edu",
                passwordEncoder.encode("instructor123"),
                "Dr. Rajesh Sharma",
                Role.ROLE_INSTRUCTOR
        ));
        Instructor instructor1 = instructorRepository.save(
                new Instructor(instructorUser1, "Computer Science", "Java & Spring Boot", "9876543210")
        );

        User instructorUser2 = userRepository.save(new User(
                "prof.mehta",
                "mehta@cait.edu",
                passwordEncoder.encode("instructor123"),
                "Prof. Anita Mehta",
                Role.ROLE_INSTRUCTOR
        ));
        Instructor instructor2 = instructorRepository.save(
                new Instructor(instructorUser2, "Information Technology", "Relational Databases & SQL", "9876543211")
        );

        User studentUser1 = userRepository.save(new User(
                "student1",
                "student1@cait.edu",
                passwordEncoder.encode("student123"),
                "Aarav Patel",
                Role.ROLE_STUDENT
        ));
        Student student1 = studentRepository.save(
                new Student(studentUser1, "CS2026-001", "Computer Science", 4, "9123456780")
        );

        User studentUser2 = userRepository.save(new User(
                "student2",
                "student2@cait.edu",
                passwordEncoder.encode("student123"),
                "Priya Verma",
                Role.ROLE_STUDENT
        ));
        Student student2 = studentRepository.save(
                new Student(studentUser2, "IT2026-002", "Information Technology", 4, "9123456781")
        );

        Course springCourse = courseRepository.save(new Course(
                "CS301",
                "Spring Boot & REST APIs",
                "Build layered backend applications with Spring Boot, Hibernate, and Spring Security.",
                4,
                30,
                instructor1
        ));

        Course dbCourse = courseRepository.save(new Course(
                "IT205",
                "Database Management Systems",
                "Relational schema design, normalization, indexing, and SQL querying with MySQL.",
                3,
                25,
                instructor2
        ));

        courseRepository.save(new Course(
                "CS310",
                "Web Application Security",
                "Authentication, role-based access control, sessions, and secure API design.",
                3,
                20,
                instructor1
        ));

        enrollmentRepository.save(new Enrollment(student1, springCourse));
        enrollmentRepository.save(new Enrollment(student2, dbCourse));
    }
}
