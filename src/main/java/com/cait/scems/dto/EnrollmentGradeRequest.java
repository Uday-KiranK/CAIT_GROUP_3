package com.cait.scems.dto;

import com.cait.scems.entity.EnrollmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class EnrollmentGradeRequest {

    @NotNull(message = "Enrollment status is required")
    private EnrollmentStatus status;

    @Pattern(regexp = "^$|^(A\\+|A|A-|B\\+|B|B-|C\\+|C|C-|D|F)$",
             message = "Grade must be a valid letter grade (A+, A, A-, B+, B, B-, C+, C, C-, D, F)")
    private String grade;

    public EnrollmentGradeRequest() {
    }

    public EnrollmentGradeRequest(EnrollmentStatus status, String grade) {
        this.status = status;
        this.grade = grade;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }
}
