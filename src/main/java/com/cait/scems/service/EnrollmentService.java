package com.cait.scems.service;

import com.cait.scems.dto.EnrollmentGradeRequest;
import com.cait.scems.dto.EnrollmentRequest;
import com.cait.scems.dto.EnrollmentResponse;
import java.util.List;

public interface EnrollmentService {

    EnrollmentResponse enroll(EnrollmentRequest request);

    List<EnrollmentResponse> getAllEnrollments();

    List<EnrollmentResponse> getMyEnrollments();

    List<EnrollmentResponse> getEnrollmentsByCourse(Long courseId);

    List<EnrollmentResponse> getEnrollmentsForCurrentInstructor();

    EnrollmentResponse updateGradeOrStatus(Long enrollmentId, EnrollmentGradeRequest request);

    void removeGrade(Long enrollmentId);

    EnrollmentResponse dropEnrollment(Long enrollmentId);
}
