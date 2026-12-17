package com.onlineedu.service;

import com.onlineedu.entity.Course;
import com.onlineedu.security.LoginUser;
import java.util.List;

public interface EnrollmentService {
    void enroll(LoginUser student, String courseId);

    List<Course> listMyCourses(LoginUser student);
}
