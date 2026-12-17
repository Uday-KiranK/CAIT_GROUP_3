package com.cait.scems.service;

import com.cait.scems.dto.StudentCreateRequest;
import com.cait.scems.dto.StudentResponse;
import com.cait.scems.dto.StudentUpdateRequest;
import java.util.List;

public interface StudentService {

    StudentResponse createStudent(StudentCreateRequest request);

    List<StudentResponse> getAllStudents();

    StudentResponse getStudentById(Long id);

    StudentResponse getMyProfile();

    StudentResponse updateStudent(Long id, StudentUpdateRequest request);

    void deleteStudent(Long id);
}
