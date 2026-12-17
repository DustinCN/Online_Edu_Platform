package com.onlineedu.dao.impl;

import com.onlineedu.dao.StudentDao;
import com.onlineedu.entity.Student;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class StudentDaoImpl implements StudentDao {
    private static final String COLUMNS = "student_id, name, gender, birth_date, id_card, phone, email, enroll_year, major, class_name, password_hash, created_at, updated_at";
    private static final RowMapper<Student> ROW_MAPPER = (rs, rowNum) -> {
        Student student = new Student();
        student.setStudentId(rs.getString("student_id"));
        student.setName(rs.getString("name"));
        student.setGender(rs.getString("gender"));
        Date birthDate = rs.getDate("birth_date");
        student.setBirthDate(birthDate == null ? null : birthDate.toLocalDate());
        student.setIdCard(rs.getString("id_card"));
        student.setPhone(rs.getString("phone"));
        student.setEmail(rs.getString("email"));
        student.setEnrollYear(rs.getInt("enroll_year"));
        student.setMajor(rs.getString("major"));
        student.setClassName(rs.getString("class_name"));
        student.setPasswordHash(rs.getString("password_hash"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        student.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        student.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        return student;
    };
    private final JdbcTemplate jdbcTemplate;

    public StudentDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Student> findByAccount(String studentId) {
        List<Student> students = this.jdbcTemplate.query("SELECT " + COLUMNS + " FROM Student WHERE student_id = ?", ROW_MAPPER, studentId);
        return students.stream().findFirst();
    }

    @Override
    public boolean existsByAccount(String studentId) {
        Integer count = this.jdbcTemplate.queryForObject("SELECT COUNT(1) FROM Student WHERE student_id = ?", Integer.class, studentId);
        return count != null && count > 0;
    }

    @Override
    public int insert(Student student) {
        String sql = "INSERT INTO Student (student_id, name, gender, birth_date, id_card, phone, email, enroll_year, major, class_name, password_hash) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return this.jdbcTemplate.update(sql, student.getStudentId(), student.getName(), student.getGender(), student.getBirthDate(), student.getIdCard(), student.getPhone(), student.getEmail(), student.getEnrollYear(), student.getMajor(), student.getClassName(), student.getPasswordHash());
    }

    @Override
    public int updateBasicInfo(Student student) {
        String sql = "UPDATE Student SET name = ?, gender = ?, birth_date = ?, phone = ?, email = ?, major = ?, class_name = ? WHERE student_id = ?";
        return this.jdbcTemplate.update(sql, student.getName(), student.getGender(), student.getBirthDate(), student.getPhone(), student.getEmail(), student.getMajor(), student.getClassName(), student.getStudentId());
    }
}
