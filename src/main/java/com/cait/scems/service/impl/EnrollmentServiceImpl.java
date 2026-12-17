package com.cait.scems.service.impl;

import com.cait.scems.dto.EnrollmentGradeRequest;
import com.cait.scems.dto.EnrollmentRequest;
import com.cait.scems.dto.EnrollmentResponse;
import com.cait.scems.entity.Course;
import com.cait.scems.entity.Enrollment;
import com.cait.scems.entity.EnrollmentStatus;
import com.cait.scems.entity.Instructor;
import com.cait.scems.entity.Role;
import com.cait.scems.entity.Student;
import com.cait.scems.entity.User;
import com.cait.scems.exception.DuplicateResourceException;
import com.cait.scems.exception.EnrollmentException;
import com.cait.scems.exception.ResourceNotFoundException;
import com.cait.scems.exception.UnauthorizedActionException;
import com.cait.scems.repository.CourseRepository;
import com.cait.scems.repository.EnrollmentRepository;
import com.cait.scems.repository.InstructorRepository;
import com.cait.scems.repository.StudentRepository;
import com.cait.scems.service.EnrollmentService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final UserAccountHelper userAccountHelper;
    private final DtoMapper dtoMapper;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
                                 StudentRepository studentRepository,
                                 CourseRepository courseRepository,
                                 InstructorRepository instructorRepository,
                                 UserAccountHelper userAccountHelper,
                                 DtoMapper dtoMapper) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
        this.userAccountHelper = userAccountHelper;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional
    public EnrollmentResponse enroll(EnrollmentRequest request) {
        User currentUser = userAccountHelper.getCurrentUser();
        Student student = resolveTargetStudent(currentUser, request.getStudentId());

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + request.getCourseId()));

        Optional<Enrollment> existingOpt = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), course.getId());
        if (existingOpt.isPresent()) {
            Enrollment existing = existingOpt.get();
            if (existing.getStatus() == EnrollmentStatus.ENROLLED || existing.getStatus() == EnrollmentStatus.COMPLETED) {
                throw new DuplicateResourceException("Student is already enrolled in or has completed course " + course.getCourseCode());
            }
        }

        long activeEnrolled = enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.ENROLLED);
        if (activeEnrolled >= course.getMaxCapacity()) {
            throw new EnrollmentException("Course " + course.getCourseCode() + " has reached its maximum capacity of " + course.getMaxCapacity());
        }

        Enrollment enrollment;
        if (existingOpt.isPresent()) {
            // Reactivate previously dropped enrollment to preserve the unique (student_id, course_id) row
            enrollment = existingOpt.get();
            enrollment.setStatus(EnrollmentStatus.ENROLLED);
            enrollment.setEnrolledAt(LocalDateTime.now());
            enrollment.setGrade(null);
        } else {
            enrollment = new Enrollment(student, course);
        }

        Enrollment saved = enrollmentRepository.save(enrollment);
        return dtoMapper.toEnrollmentResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getAllEnrollments() {
        return enrollmentRepository.findAll().stream()
                .map(dtoMapper::toEnrollmentResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getMyEnrollments() {
        User currentUser = userAccountHelper.getCurrentUser();
        Student student = studentRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user"));
        return enrollmentRepository.findByStudentId(student.getId()).stream()
                .map(dtoMapper::toEnrollmentResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        User currentUser = userAccountHelper.getCurrentUser();
        if (currentUser.getRole() == Role.ROLE_STUDENT) {
            throw new UnauthorizedActionException("Students can view only their own enrollments");
        }
        if (currentUser.getRole() == Role.ROLE_INSTRUCTOR) {
            verifyInstructorTeachesCourse(currentUser, course);
        }

        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(dtoMapper::toEnrollmentResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsForCurrentInstructor() {
        User currentUser = userAccountHelper.getCurrentUser();
        Instructor instructor = instructorRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor profile not found for current user"));
        return enrollmentRepository.findByCourseInstructorId(instructor.getId()).stream()
                .map(dtoMapper::toEnrollmentResponse)
                .toList();
    }

    @Override
    @Transactional
    public EnrollmentResponse updateGradeOrStatus(Long enrollmentId, EnrollmentGradeRequest request) {
        Enrollment enrollment = findEnrollmentOrThrow(enrollmentId);
        User currentUser = userAccountHelper.getCurrentUser();

        if (!userAccountHelper.isAdmin(currentUser)) {
            verifyInstructorTeachesCourse(currentUser, enrollment.getCourse());
        }

        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new EnrollmentException("Cannot grade or update a dropped enrollment");
        }
        if (request.getStatus() == EnrollmentStatus.DROPPED) {
            throw new EnrollmentException("Use the drop endpoint to drop an enrollment");
        }

        enrollment.setStatus(request.getStatus());
        if (request.getStatus() == EnrollmentStatus.ENROLLED) {
            enrollment.setGrade(null);
        } else if (request.getGrade() != null && !request.getGrade().isBlank()) {
            enrollment.setGrade(request.getGrade().trim().toUpperCase());
        } else {
            enrollment.setGrade(null);
        }

        Enrollment updated = enrollmentRepository.save(enrollment);
        return dtoMapper.toEnrollmentResponse(updated);
    }

    @Override
    @Transactional
    public void removeGrade(Long enrollmentId) {
        Enrollment enrollment = findEnrollmentOrThrow(enrollmentId);
        User currentUser = userAccountHelper.getCurrentUser();

        if (!userAccountHelper.isAdmin(currentUser)) {
            verifyInstructorTeachesCourse(currentUser, enrollment.getCourse());
        }
        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new EnrollmentException("Cannot remove a grade from a dropped enrollment");
        }

        enrollment.setGrade(null);
        enrollmentRepository.save(enrollment);
    }

    @Override
    @Transactional
    public EnrollmentResponse dropEnrollment(Long enrollmentId) {
        Enrollment enrollment = findEnrollmentOrThrow(enrollmentId);
        User currentUser = userAccountHelper.getCurrentUser();

        if (!userAccountHelper.isAdmin(currentUser)
                && !enrollment.getStudent().getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedActionException("You can only drop your own enrollments");
        }

        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new EnrollmentException("Enrollment is already dropped");
        }
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
            throw new EnrollmentException("Cannot drop a course that has already been completed");
        }

        enrollment.setStatus(EnrollmentStatus.DROPPED);
        enrollment.setGrade(null);
        Enrollment updated = enrollmentRepository.save(enrollment);
        return dtoMapper.toEnrollmentResponse(updated);
    }

    private Student resolveTargetStudent(User currentUser, Long requestedStudentId) {
        if (userAccountHelper.isAdmin(currentUser)) {
            if (requestedStudentId == null) {
                throw new EnrollmentException("Admin must provide studentId when enrolling a student");
            }
            return studentRepository.findById(requestedStudentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + requestedStudentId));
        }

        Student currentStudent = studentRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user"));
        if (requestedStudentId != null && !requestedStudentId.equals(currentStudent.getId())) {
            throw new UnauthorizedActionException("Students can only enroll themselves");
        }
        return currentStudent;
    }

    private void verifyInstructorTeachesCourse(User currentUser, Course course) {
        Instructor assigned = course.getInstructor();
        if (assigned == null || !assigned.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedActionException("You are not assigned as the instructor for course " + course.getCourseCode());
        }
    }

    private Enrollment findEnrollmentOrThrow(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));
    }
}
