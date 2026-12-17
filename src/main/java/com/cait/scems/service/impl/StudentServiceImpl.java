package com.cait.scems.service.impl;

import com.cait.scems.dto.StudentCreateRequest;
import com.cait.scems.dto.StudentResponse;
import com.cait.scems.dto.StudentUpdateRequest;
import com.cait.scems.entity.Enrollment;
import com.cait.scems.entity.Role;
import com.cait.scems.entity.Student;
import com.cait.scems.entity.User;
import com.cait.scems.exception.DuplicateResourceException;
import com.cait.scems.exception.ResourceNotFoundException;
import com.cait.scems.exception.UnauthorizedActionException;
import com.cait.scems.repository.EnrollmentRepository;
import com.cait.scems.repository.StudentRepository;
import com.cait.scems.service.StudentService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserAccountHelper userAccountHelper;
    private final DtoMapper dtoMapper;

    public StudentServiceImpl(StudentRepository studentRepository,
                              EnrollmentRepository enrollmentRepository,
                              UserAccountHelper userAccountHelper,
                              DtoMapper dtoMapper) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userAccountHelper = userAccountHelper;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional
    public StudentResponse createStudent(StudentCreateRequest request) {
        String normalizedRoll = request.getRollNumber().trim().toUpperCase();
        if (studentRepository.existsByRollNumber(normalizedRoll)) {
            throw new DuplicateResourceException("Roll number '" + normalizedRoll + "' already exists");
        }

        User user = userAccountHelper.createUserAccount(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getFullName(),
                Role.ROLE_STUDENT
        );

        Student student = new Student(
                user,
                normalizedRoll,
                request.getDepartment().trim(),
                request.getSemester(),
                request.getPhone() != null ? request.getPhone().trim() : null
        );
        Student saved = studentRepository.save(student);
        return dtoMapper.toStudentResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(dtoMapper::toStudentResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = findStudentOrThrow(id);
        User currentUser = userAccountHelper.getCurrentUser();

        if (currentUser.getRole() == Role.ROLE_STUDENT
                && !student.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedActionException("Students can only view their own profile");
        }
        return dtoMapper.toStudentResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getMyProfile() {
        User currentUser = userAccountHelper.getCurrentUser();
        Student student = studentRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user"));
        return dtoMapper.toStudentResponse(student);
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentUpdateRequest request) {
        Student student = findStudentOrThrow(id);
        User currentUser = userAccountHelper.getCurrentUser();

        if (!userAccountHelper.isAdmin(currentUser)
                && !student.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedActionException("You can only update your own student profile");
        }

        userAccountHelper.updateUserProfile(student.getUser(), request.getEmail(), request.getFullName());
        student.setDepartment(request.getDepartment().trim());
        student.setSemester(request.getSemester());
        student.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);

        Student updated = studentRepository.save(student);
        return dtoMapper.toStudentResponse(updated);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = findStudentOrThrow(id);
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.getId());
        if (!enrollments.isEmpty()) {
            enrollmentRepository.deleteAll(enrollments);
        }
        studentRepository.delete(student);
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }
}
