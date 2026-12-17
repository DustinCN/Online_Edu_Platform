package com.onlineedu.dao.impl;

import com.onlineedu.dao.TeacherDao;
import com.onlineedu.entity.Teacher;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class TeacherDaoImpl implements TeacherDao {
    private static final String COLUMNS = "teacher_id, name, gender, title, phone, email, department, password_hash, created_at, updated_at";
    private static final RowMapper<Teacher> ROW_MAPPER = (rs, rowNum) -> {
        Teacher teacher = new Teacher();
        teacher.setTeacherId(rs.getString("teacher_id"));
        teacher.setName(rs.getString("name"));
        teacher.setGender(rs.getString("gender"));
        teacher.setTitle(rs.getString("title"));
        teacher.setPhone(rs.getString("phone"));
        teacher.setEmail(rs.getString("email"));
        teacher.setDepartment(rs.getString("department"));
        teacher.setPasswordHash(rs.getString("password_hash"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        teacher.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        teacher.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        return teacher;
    };
    private final JdbcTemplate jdbcTemplate;

    public TeacherDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Teacher> findByAccount(String teacherId) {
        List<Teacher> teachers = this.jdbcTemplate.query("SELECT " + COLUMNS + " FROM Teacher WHERE teacher_id = ?", ROW_MAPPER, teacherId);
        return teachers.stream().findFirst();
    }

    @Override
    public boolean existsByAccount(String teacherId) {
        Integer count = this.jdbcTemplate.queryForObject("SELECT COUNT(1) FROM Teacher WHERE teacher_id = ?", Integer.class, teacherId);
        return count != null && count > 0;
    }

    @Override
    public int insert(Teacher teacher) {
        String sql = "INSERT INTO Teacher (teacher_id, name, gender, title, phone, email, department, password_hash) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return this.jdbcTemplate.update(sql, teacher.getTeacherId(), teacher.getName(), teacher.getGender(), teacher.getTitle(), teacher.getPhone(), teacher.getEmail(), teacher.getDepartment(), teacher.getPasswordHash());
    }

    @Override
    public int updateBasicInfo(Teacher teacher) {
        String sql = "UPDATE Teacher SET name = ?, gender = ?, title = ?, phone = ?, email = ?, department = ? WHERE teacher_id = ?";
        return this.jdbcTemplate.update(sql, teacher.getName(), teacher.getGender(), teacher.getTitle(), teacher.getPhone(), teacher.getEmail(), teacher.getDepartment(), teacher.getTeacherId());
    }
}
