package com.onlineedu.dao;

import com.onlineedu.entity.Teacher;
import java.util.Optional;

public interface TeacherDao {
    Optional<Teacher> findByAccount(String teacherId);

    boolean existsByAccount(String teacherId);

    int insert(Teacher teacher);

    int updateBasicInfo(Teacher teacher);
}
