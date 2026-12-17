package com.cait.scems.controller;

import com.cait.scems.dto.EnrollmentGradeRequest;
import com.cait.scems.dto.EnrollmentRequest;
import com.cait.scems.dto.EnrollmentResponse;
import com.cait.scems.service.EnrollmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Course enrollment, status tracking, and grading.
 */
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public EnrollmentResponse enroll(@Valid @RequestBody EnrollmentRequest request) {
        return enrollmentService.enroll(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<EnrollmentResponse> getAllEnrollments() {
        return enrollmentService.getAllEnrollments();
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public List<EnrollmentResponse> getMyEnrollments() {
        return enrollmentService.getMyEnrollments();
    }

    @GetMapping("/teaching")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public List<EnrollmentResponse> getEnrollmentsForCurrentInstructor() {
        return enrollmentService.getEnrollmentsForCurrentInstructor();
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public List<EnrollmentResponse> getEnrollmentsByCourse(@PathVariable Long courseId) {
        return enrollmentService.getEnrollmentsByCourse(courseId);
    }

    @PutMapping("/{id}/grade")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public EnrollmentResponse updateGradeOrStatus(@PathVariable Long id, @Valid @RequestBody EnrollmentGradeRequest request) {
        return enrollmentService.updateGradeOrStatus(id, request);
    }

    @DeleteMapping("/{id}/grade")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeGrade(@PathVariable Long id) {
        enrollmentService.removeGrade(id);
    }

    @PutMapping("/{id}/drop")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public EnrollmentResponse dropEnrollment(@PathVariable Long id) {
        return enrollmentService.dropEnrollment(id);
    }
}
