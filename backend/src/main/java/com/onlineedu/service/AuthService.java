package com.onlineedu.service;

import com.onlineedu.dto.LoginRequest;
import com.onlineedu.dto.LoginResponse;
import com.onlineedu.dto.StudentRegisterRequest;
import com.onlineedu.dto.TeacherRegisterRequest;

public interface AuthService {
    void registerStudent(StudentRegisterRequest request);

    void registerTeacher(TeacherRegisterRequest request);

    LoginResponse login(LoginRequest request);
}
