package com.cait.scems.controller;

import com.cait.scems.dto.CourseRequest;
import com.cait.scems.dto.CourseResponse;
import com.cait.scems.dto.CourseSummaryResponse;
import com.cait.scems.service.CourseService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * CRUD endpoints for courses, instructor assignment, and enrollment summaries.
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CourseResponse createCourse(@Valid @RequestBody CourseRequest request) {
        return courseService.createCourse(request);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<CourseResponse> getAllCourses(@RequestParam(required = false) String search) {
        return courseService.getAllCourses(search);
    }

    @GetMapping("/summaries")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public List<CourseSummaryResponse> getAllCourseSummaries() {
        return courseService.getAllCourseSummaries();
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public List<CourseResponse> getMyAssignedCourses() {
        return courseService.getMyAssignedCourses();
    }

    @GetMapping("/instructor/{instructorId}")
    @PreAuthorize("isAuthenticated()")
    public List<CourseResponse> getCoursesByInstructor(@PathVariable Long instructorId) {
        return courseService.getCoursesByInstructor(instructorId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public CourseResponse getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id);
    }

    @GetMapping("/{id}/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public CourseSummaryResponse getCourseSummary(@PathVariable Long id) {
        return courseService.getCourseSummary(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CourseResponse updateCourse(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return courseService.updateCourse(id, request);
    }

    @PutMapping("/{id}/assign-instructor/{instructorId}")
    @PreAuthorize("hasRole('ADMIN')")
    public CourseResponse assignInstructor(@PathVariable Long id, @PathVariable Long instructorId) {
        return courseService.assignInstructor(id, instructorId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
    }
}
