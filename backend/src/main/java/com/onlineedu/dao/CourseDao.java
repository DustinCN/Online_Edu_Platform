package com.onlineedu.dao;

import com.onlineedu.entity.Course;
import java.util.List;
import java.util.Optional;

public interface CourseDao {
    Optional<Course> findById(String courseId);

    boolean existsById(String courseId);

    List<Course> findOpenCourses(String keyword);

    List<Course> findByTeacherId(String teacherId);

    List<Course> findSelectedByStudentId(String studentId);

    int insert(Course course);

    int update(Course course);

    int updateStatus(String courseId, String teacherId, int status);

    int deleteById(String courseId);
}
