package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.dto.LoginRequest;
import com.onlineedu.dto.LoginResponse;
import com.onlineedu.dto.StudentRegisterRequest;
import com.onlineedu.dto.TeacherRegisterRequest;
import com.onlineedu.service.AuthService;
import javax.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/student/register")
    public Result<Void> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        this.authService.registerStudent(request);
        return Result.ok();
    }

    @PostMapping("/teacher/register")
    public Result<Void> registerTeacher(@Valid @RequestBody TeacherRegisterRequest request) {
        this.authService.registerTeacher(request);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(this.authService.login(request));
    }
}
