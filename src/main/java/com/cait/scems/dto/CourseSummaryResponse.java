package com.cait.scems.dto;

public class CourseSummaryResponse {

    private Long courseId;
    private String courseCode;
    private String title;
    private String instructorName;
    private Integer maxCapacity;
    private long activeEnrolledCount;
    private long completedCount;
    private long droppedCount;
    private long availableSeats;

    public CourseSummaryResponse() {
    }

    public CourseSummaryResponse(Long courseId, String courseCode, String title, String instructorName,
                                 Integer maxCapacity, long activeEnrolledCount, long completedCount,
                                 long droppedCount, long availableSeats) {
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.title = title;
        this.instructorName = instructorName;
        this.maxCapacity = maxCapacity;
        this.activeEnrolledCount = activeEnrolledCount;
        this.completedCount = completedCount;
        this.droppedCount = droppedCount;
        this.availableSeats = availableSeats;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public Integer getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(Integer maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public long getActiveEnrolledCount() {
        return activeEnrolledCount;
    }

    public void setActiveEnrolledCount(long activeEnrolledCount) {
        this.activeEnrolledCount = activeEnrolledCount;
    }

    public long getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(long completedCount) {
        this.completedCount = completedCount;
    }

    public long getDroppedCount() {
        return droppedCount;
    }

    public void setDroppedCount(long droppedCount) {
        this.droppedCount = droppedCount;
    }

    public long getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(long availableSeats) {
        this.availableSeats = availableSeats;
    }
}
