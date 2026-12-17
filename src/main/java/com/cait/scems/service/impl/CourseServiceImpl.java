package com.cait.scems.service.impl;

import com.cait.scems.dto.CourseRequest;
import com.cait.scems.dto.CourseResponse;
import com.cait.scems.dto.CourseSummaryResponse;
import com.cait.scems.entity.Course;
import com.cait.scems.entity.Enrollment;
import com.cait.scems.entity.EnrollmentStatus;
import com.cait.scems.entity.Instructor;
import com.cait.scems.entity.Role;
import com.cait.scems.entity.User;
import com.cait.scems.exception.DuplicateResourceException;
import com.cait.scems.exception.EnrollmentException;
import com.cait.scems.exception.ResourceNotFoundException;
import com.cait.scems.exception.UnauthorizedActionException;
import com.cait.scems.repository.CourseRepository;
import com.cait.scems.repository.EnrollmentRepository;
import com.cait.scems.repository.InstructorRepository;
import com.cait.scems.service.CourseService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserAccountHelper userAccountHelper;
    private final DtoMapper dtoMapper;

    public CourseServiceImpl(CourseRepository courseRepository,
                             InstructorRepository instructorRepository,
                             EnrollmentRepository enrollmentRepository,
                             UserAccountHelper userAccountHelper,
                             DtoMapper dtoMapper) {
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userAccountHelper = userAccountHelper;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        String normalizedCode = request.getCourseCode().trim().toUpperCase();
        if (courseRepository.existsByCourseCode(normalizedCode)) {
            throw new DuplicateResourceException("Course code '" + normalizedCode + "' already exists");
        }

        Instructor instructor = resolveInstructor(request.getInstructorId());
        Course course = new Course(
                normalizedCode,
                request.getTitle().trim(),
                request.getDescription() != null ? request.getDescription().trim() : null,
                request.getCredits(),
                request.getMaxCapacity(),
                instructor
        );
        Course saved = courseRepository.save(course);
        return dtoMapper.toCourseResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses(String search) {
        List<Course> courses;
        User currentUser = userAccountHelper.getCurrentUser();
        if (currentUser.getRole() == Role.ROLE_INSTRUCTOR) {
            List<Course> assigned = courseRepository.findByInstructorId(findCurrentInstructor(currentUser).getId());
            if (search != null && !search.isBlank()) {
                String term = search.trim().toLowerCase();
                courses = assigned.stream()
                        .filter(course -> course.getTitle().toLowerCase().contains(term)
                                || course.getCourseCode().toLowerCase().contains(term))
                        .toList();
            } else {
                courses = assigned;
            }
        } else if (search != null && !search.isBlank()) {
            String term = search.trim();
            courses = courseRepository.findByTitleContainingIgnoreCaseOrCourseCodeContainingIgnoreCase(term, term);
        } else {
            courses = courseRepository.findAll();
        }
        return courses.stream().map(dtoMapper::toCourseResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        User currentUser = userAccountHelper.getCurrentUser();
        Course course = findCourseOrThrow(id);
        ensureInstructorOwnsCourse(currentUser, course);
        return dtoMapper.toCourseResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesByInstructor(Long instructorId) {
        Instructor instructor = findInstructorOrThrow(instructorId);
        User currentUser = userAccountHelper.getCurrentUser();
        if (currentUser.getRole() == Role.ROLE_INSTRUCTOR
                && !instructor.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedActionException("You can view only your assigned courses");
        }
        return courseRepository.findByInstructorId(instructorId).stream()
                .map(dtoMapper::toCourseResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getMyAssignedCourses() {
        User currentUser = userAccountHelper.getCurrentUser();
        Instructor instructor = findCurrentInstructor(currentUser);
        return courseRepository.findByInstructorId(instructor.getId()).stream()
                .map(dtoMapper::toCourseResponse)
                .toList();
    }

    @Override
    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = findCourseOrThrow(id);
        String normalizedCode = request.getCourseCode().trim().toUpperCase();

        if (!course.getCourseCode().equalsIgnoreCase(normalizedCode)
                && courseRepository.existsByCourseCode(normalizedCode)) {
            throw new DuplicateResourceException("Course code '" + normalizedCode + "' already exists");
        }

        long activeEnrolled = enrollmentRepository.countByCourseIdAndStatus(id, EnrollmentStatus.ENROLLED);
        if (request.getMaxCapacity() < activeEnrolled) {
            throw new EnrollmentException("Cannot reduce capacity below current active enrollment count (" + activeEnrolled + ")");
        }

        course.setCourseCode(normalizedCode);
        course.setTitle(request.getTitle().trim());
        course.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        course.setCredits(request.getCredits());
        course.setMaxCapacity(request.getMaxCapacity());
        course.setInstructor(resolveInstructor(request.getInstructorId()));

        Course updated = courseRepository.save(course);
        return dtoMapper.toCourseResponse(updated);
    }

    @Override
    @Transactional
    public CourseResponse assignInstructor(Long courseId, Long instructorId) {
        Course course = findCourseOrThrow(courseId);
        Instructor instructor = findInstructorOrThrow(instructorId);
        course.setInstructor(instructor);
        Course updated = courseRepository.save(course);
        return dtoMapper.toCourseResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseSummaryResponse getCourseSummary(Long courseId) {
        User currentUser = userAccountHelper.getCurrentUser();
        Course course = findCourseOrThrow(courseId);
        ensureInstructorOwnsCourse(currentUser, course);
        return dtoMapper.toCourseSummaryResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseSummaryResponse> getAllCourseSummaries() {
        User currentUser = userAccountHelper.getCurrentUser();
        List<Course> courses = currentUser.getRole() == Role.ROLE_INSTRUCTOR
                ? courseRepository.findByInstructorId(findCurrentInstructor(currentUser).getId())
                : courseRepository.findAll();
        return courses.stream()
                .map(dtoMapper::toCourseSummaryResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourseOrThrow(id);
        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(course.getId());
        if (!enrollments.isEmpty()) {
            enrollmentRepository.deleteAll(enrollments);
        }
        courseRepository.delete(course);
    }

    private Instructor resolveInstructor(Long instructorId) {
        if (instructorId == null) {
            return null;
        }
        return findInstructorOrThrow(instructorId);
    }

    private Instructor findCurrentInstructor(User currentUser) {
        return instructorRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor profile not found for current user"));
    }

    private void ensureInstructorOwnsCourse(User currentUser, Course course) {
        if (currentUser.getRole() == Role.ROLE_INSTRUCTOR
                && (course.getInstructor() == null
                || !course.getInstructor().getUser().getId().equals(currentUser.getId()))) {
            throw new UnauthorizedActionException("You can view only courses assigned to you");
        }
    }

    private Instructor findInstructorOrThrow(Long instructorId) {
        return instructorRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with id: " + instructorId));
    }

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }
}
