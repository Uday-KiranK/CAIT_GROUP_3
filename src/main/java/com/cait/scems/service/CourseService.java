package com.cait.scems.service;

import com.cait.scems.dto.CourseRequest;
import com.cait.scems.dto.CourseResponse;
import com.cait.scems.dto.CourseSummaryResponse;
import java.util.List;

public interface CourseService {

    CourseResponse createCourse(CourseRequest request);

    List<CourseResponse> getAllCourses(String search);

    CourseResponse getCourseById(Long id);

    List<CourseResponse> getCoursesByInstructor(Long instructorId);

    List<CourseResponse> getMyAssignedCourses();

    CourseResponse updateCourse(Long id, CourseRequest request);

    CourseResponse assignInstructor(Long courseId, Long instructorId);

    CourseSummaryResponse getCourseSummary(Long courseId);

    List<CourseSummaryResponse> getAllCourseSummaries();

    void deleteCourse(Long id);
}
