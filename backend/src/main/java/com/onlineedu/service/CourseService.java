package com.onlineedu.service;

import com.onlineedu.dto.CourseRequest;
import com.onlineedu.entity.Course;
import com.onlineedu.security.LoginUser;
import java.util.List;

public interface CourseService {
    List<Course> listOpenCourses(String keyword);

    Course getVisibleCourse(String courseId, LoginUser user);

    List<Course> listTeachingCourses(LoginUser teacher);

    Course create(LoginUser teacher, CourseRequest request);

    Course update(LoginUser teacher, String courseId, CourseRequest request);

    void changeStatus(LoginUser teacher, String courseId, int status);

    void delete(LoginUser teacher, String courseId);
}
