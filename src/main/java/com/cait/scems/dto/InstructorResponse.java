package com.cait.scems.dto;

public class InstructorResponse {

    private Long id;
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private String department;
    private String specialization;
    private String phone;
    private long assignedCoursesCount;

    public InstructorResponse() {
    }

    public InstructorResponse(Long id, Long userId, String username, String email, String fullName,
                              String department, String specialization, String phone, long assignedCoursesCount) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.department = department;
        this.specialization = specialization;
        this.phone = phone;
        this.assignedCoursesCount = assignedCoursesCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public long getAssignedCoursesCount() {
        return assignedCoursesCount;
    }

    public void setAssignedCoursesCount(long assignedCoursesCount) {
        this.assignedCoursesCount = assignedCoursesCount;
    }
}
