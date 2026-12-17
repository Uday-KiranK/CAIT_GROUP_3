package com.cait.scems.service;

import com.cait.scems.dto.InstructorCreateRequest;
import com.cait.scems.dto.InstructorResponse;
import com.cait.scems.dto.InstructorUpdateRequest;
import java.util.List;

public interface InstructorService {

    InstructorResponse createInstructor(InstructorCreateRequest request);

    List<InstructorResponse> getAllInstructors();

    InstructorResponse getInstructorById(Long id);

    InstructorResponse getMyProfile();

    InstructorResponse updateInstructor(Long id, InstructorUpdateRequest request);

    void deleteInstructor(Long id);
}
