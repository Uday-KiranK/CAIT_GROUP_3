package com.cait.scems.controller;

import com.cait.scems.dto.InstructorCreateRequest;
import com.cait.scems.dto.InstructorResponse;
import com.cait.scems.dto.InstructorUpdateRequest;
import com.cait.scems.service.InstructorService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * CRUD endpoints for instructor profiles.
 */
@RestController
@RequestMapping("/api/instructors")
public class InstructorController {

    private final InstructorService instructorService;

    public InstructorController(InstructorService instructorService) {
        this.instructorService = instructorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public InstructorResponse createInstructor(@Valid @RequestBody InstructorCreateRequest request) {
        return instructorService.createInstructor(request);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<InstructorResponse> getAllInstructors() {
        return instructorService.getAllInstructors();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public InstructorResponse getMyProfile() {
        return instructorService.getMyProfile();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public InstructorResponse getInstructorById(@PathVariable Long id) {
        return instructorService.getInstructorById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public InstructorResponse updateInstructor(@PathVariable Long id, @Valid @RequestBody InstructorUpdateRequest request) {
        return instructorService.updateInstructor(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteInstructor(@PathVariable Long id) {
        instructorService.deleteInstructor(id);
    }
}
