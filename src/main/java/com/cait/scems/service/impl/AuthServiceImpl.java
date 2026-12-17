package com.cait.scems.service.impl;

import com.cait.scems.dto.AuthResponse;
import com.cait.scems.dto.LoginRequest;
import com.cait.scems.dto.StudentCreateRequest;
import com.cait.scems.dto.StudentResponse;
import com.cait.scems.entity.User;
import com.cait.scems.service.AuthService;
import com.cait.scems.service.StudentService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final StudentService studentService;
    private final UserAccountHelper userAccountHelper;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           SecurityContextRepository securityContextRepository,
                           StudentService studentService,
                           UserAccountHelper userAccountHelper) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.studentService = studentService;
        this.userAccountHelper = userAccountHelper;
    }

    @Override
    @Transactional
    public StudentResponse registerStudent(StudentCreateRequest request) {
        return studentService.createStudent(request);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername().trim(), request.getPassword())
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        // Explicitly save SecurityContext into HttpSession so JSESSIONID persists across requests
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        User user = userAccountHelper.getCurrentUser();
        return new AuthResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                "Login successful"
        );
    }

    @Override
    public AuthResponse logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        new SecurityContextLogoutHandler().logout(httpRequest, httpResponse, authentication);

        Cookie cookie = new Cookie("JSESSIONID", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        httpResponse.addCookie(cookie);

        return new AuthResponse(null, null, null, null, null, "Logout successful");
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse getCurrentUser() {
        User user = userAccountHelper.getCurrentUser();
        return new AuthResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                "Authenticated user retrieved"
        );
    }
}
