package com.onlineedu.dao;

import com.onlineedu.entity.Student;
import java.util.Optional;

public interface StudentDao {
    Optional<Student> findByAccount(String studentId);

    boolean existsByAccount(String studentId);

    int insert(Student student);

    int updateBasicInfo(Student student);
}
