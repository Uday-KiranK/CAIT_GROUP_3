package com.cait.scems.service.impl;

import com.cait.scems.dto.CourseResponse;
import com.cait.scems.dto.CourseSummaryResponse;
import com.cait.scems.dto.EnrollmentResponse;
import com.cait.scems.dto.InstructorResponse;
import com.cait.scems.dto.StudentResponse;
import com.cait.scems.entity.Course;
import com.cait.scems.entity.Enrollment;
import com.cait.scems.entity.EnrollmentStatus;
import com.cait.scems.entity.Instructor;
import com.cait.scems.entity.Student;
import com.cait.scems.entity.User;
import com.cait.scems.repository.CourseRepository;
import com.cait.scems.repository.EnrollmentRepository;
import org.springframework.stereotype.Component;

/**
 * Centralizes Entity-to-DTO conversions across services.
 */
@Component
public class DtoMapper {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public DtoMapper(CourseRepository courseRepository, EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public StudentResponse toStudentResponse(Student student) {
        User user = student.getUser();
        return new StudentResponse(
                student.getId(),
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                student.getRollNumber(),
                student.getDepartment(),
                student.getSemester(),
                student.getPhone()
        );
    }

    public InstructorResponse toInstructorResponse(Instructor instructor) {
        User user = instructor.getUser();
        long assignedCount = courseRepository.countByInstructorId(instructor.getId());
        return new InstructorResponse(
                instructor.getId(),
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                instructor.getDepartment(),
                instructor.getSpecialization(),
                instructor.getPhone(),
                assignedCount
        );
    }

    public CourseResponse toCourseResponse(Course course) {
        long enrolledCount = enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.ENROLLED);
        long availableSeats = Math.max(0, course.getMaxCapacity() - enrolledCount);

        Instructor instructor = course.getInstructor();
        Long instructorId = instructor != null ? instructor.getId() : null;
        String instructorName = instructor != null ? instructor.getUser().getFullName() : "Unassigned";
        String instructorDepartment = instructor != null ? instructor.getDepartment() : null;

        return new CourseResponse(
                course.getId(),
                course.getCourseCode(),
                course.getTitle(),
                course.getDescription(),
                course.getCredits(),
                course.getMaxCapacity(),
                enrolledCount,
                availableSeats,
                instructorId,
                instructorName,
                instructorDepartment
        );
    }

    public CourseSummaryResponse toCourseSummaryResponse(Course course) {
        long activeEnrolled = enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.ENROLLED);
        long completed = enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.COMPLETED);
        long dropped = enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.DROPPED);
        long availableSeats = Math.max(0, course.getMaxCapacity() - activeEnrolled);

        String instructorName = course.getInstructor() != null
                ? course.getInstructor().getUser().getFullName()
                : "Unassigned";

        return new CourseSummaryResponse(
                course.getId(),
                course.getCourseCode(),
                course.getTitle(),
                instructorName,
                course.getMaxCapacity(),
                activeEnrolled,
                completed,
                dropped,
                availableSeats
        );
    }

    public EnrollmentResponse toEnrollmentResponse(Enrollment enrollment) {
        Student student = enrollment.getStudent();
        Course course = enrollment.getCourse();
        String instructorName = course.getInstructor() != null
                ? course.getInstructor().getUser().getFullName()
                : "Unassigned";

        return new EnrollmentResponse(
                enrollment.getId(),
                student.getId(),
                student.getRollNumber(),
                student.getUser().getFullName(),
                student.getUser().getEmail(),
                student.getDepartment(),
                student.getSemester(),
                course.getId(),
                course.getCourseCode(),
                course.getTitle(),
                instructorName,
                enrollment.getEnrolledAt(),
                enrollment.getStatus(),
                enrollment.getGrade()
        );
    }
}
