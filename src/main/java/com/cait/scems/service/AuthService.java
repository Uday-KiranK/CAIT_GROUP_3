package com.cait.scems.service;

import com.cait.scems.dto.AuthResponse;
import com.cait.scems.dto.LoginRequest;
import com.cait.scems.dto.StudentCreateRequest;
import com.cait.scems.dto.StudentResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    StudentResponse registerStudent(StudentCreateRequest request);

    AuthResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse);

    AuthResponse logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse);

    AuthResponse getCurrentUser();
}
