package com.cait.scems.service.impl;

import com.cait.scems.dto.InstructorCreateRequest;
import com.cait.scems.dto.InstructorResponse;
import com.cait.scems.dto.InstructorUpdateRequest;
import com.cait.scems.entity.Course;
import com.cait.scems.entity.Instructor;
import com.cait.scems.entity.Role;
import com.cait.scems.entity.User;
import com.cait.scems.exception.ResourceNotFoundException;
import com.cait.scems.exception.UnauthorizedActionException;
import com.cait.scems.repository.CourseRepository;
import com.cait.scems.repository.InstructorRepository;
import com.cait.scems.service.InstructorService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InstructorServiceImpl implements InstructorService {

    private final InstructorRepository instructorRepository;
    private final CourseRepository courseRepository;
    private final UserAccountHelper userAccountHelper;
    private final DtoMapper dtoMapper;

    public InstructorServiceImpl(InstructorRepository instructorRepository,
                                 CourseRepository courseRepository,
                                 UserAccountHelper userAccountHelper,
                                 DtoMapper dtoMapper) {
        this.instructorRepository = instructorRepository;
        this.courseRepository = courseRepository;
        this.userAccountHelper = userAccountHelper;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional
    public InstructorResponse createInstructor(InstructorCreateRequest request) {
        User user = userAccountHelper.createUserAccount(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getFullName(),
                Role.ROLE_INSTRUCTOR
        );

        Instructor instructor = new Instructor(
                user,
                request.getDepartment().trim(),
                request.getSpecialization() != null ? request.getSpecialization().trim() : null,
                request.getPhone() != null ? request.getPhone().trim() : null
        );
        Instructor saved = instructorRepository.save(instructor);
        return dtoMapper.toInstructorResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorResponse> getAllInstructors() {
        return instructorRepository.findAll().stream()
                .map(dtoMapper::toInstructorResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorResponse getInstructorById(Long id) {
        Instructor instructor = findInstructorOrThrow(id);
        return dtoMapper.toInstructorResponse(instructor);
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorResponse getMyProfile() {
        User currentUser = userAccountHelper.getCurrentUser();
        Instructor instructor = instructorRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor profile not found for current user"));
        return dtoMapper.toInstructorResponse(instructor);
    }

    @Override
    @Transactional
    public InstructorResponse updateInstructor(Long id, InstructorUpdateRequest request) {
        Instructor instructor = findInstructorOrThrow(id);
        User currentUser = userAccountHelper.getCurrentUser();

        if (!userAccountHelper.isAdmin(currentUser)
                && !instructor.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedActionException("You can only update your own instructor profile");
        }

        userAccountHelper.updateUserProfile(instructor.getUser(), request.getEmail(), request.getFullName());
        instructor.setDepartment(request.getDepartment().trim());
        instructor.setSpecialization(request.getSpecialization() != null ? request.getSpecialization().trim() : null);
        instructor.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);

        Instructor updated = instructorRepository.save(instructor);
        return dtoMapper.toInstructorResponse(updated);
    }

    @Override
    @Transactional
    public void deleteInstructor(Long id) {
        Instructor instructor = findInstructorOrThrow(id);
        List<Course> assignedCourses = courseRepository.findByInstructorId(instructor.getId());
        for (Course course : assignedCourses) {
            course.setInstructor(null);
        }
        courseRepository.saveAll(assignedCourses);
        instructorRepository.delete(instructor);
    }

    private Instructor findInstructorOrThrow(Long id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with id: " + id));
    }
}
