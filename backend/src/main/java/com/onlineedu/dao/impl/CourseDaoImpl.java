package com.onlineedu.dao.impl;

import com.onlineedu.dao.CourseDao;
import com.onlineedu.entity.Course;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
public class CourseDaoImpl implements CourseDao {
    private static final String BASE_SELECT = "SELECT c.course_id, c.course_name, c.credit, c.hours, c.course_type, c.semester, c.description, c.teacher_id, c.status, c.created_at, c.updated_at, t.name AS teacher_name FROM Course c JOIN Teacher t ON c.teacher_id = t.teacher_id ";
    private static final RowMapper<Course> ROW_MAPPER = (rs, rowNum) -> {
        Course course = new Course();
        course.setCourseId(rs.getString("course_id"));
        course.setCourseName(rs.getString("course_name"));
        course.setCredit(rs.getBigDecimal("credit"));
        course.setHours(rs.getInt("hours"));
        course.setCourseType(rs.getString("course_type"));
        course.setSemester(rs.getString("semester"));
        course.setDescription(rs.getString("description"));
        course.setTeacherId(rs.getString("teacher_id"));
        course.setStatus(rs.getInt("status"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        course.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        course.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        course.setTeacherName(rs.getString("teacher_name"));
        return course;
    };
    private final JdbcTemplate jdbcTemplate;

    public CourseDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Course> findById(String courseId) {
        List<Course> courses = this.jdbcTemplate.query(BASE_SELECT + "WHERE c.course_id = ?", ROW_MAPPER, courseId);
        return courses.stream().findFirst();
    }

    @Override
    public boolean existsById(String courseId) {
        Integer count = this.jdbcTemplate.queryForObject("SELECT COUNT(1) FROM Course WHERE course_id = ?", Integer.class, courseId);
        return count != null && count > 0;
    }

    @Override
    public List<Course> findOpenCourses(String keyword) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE c.status = 1 ");
        ArrayList<Object> args = new ArrayList<>();
        this.appendKeyword(sql, args, keyword);
        sql.append("ORDER BY c.course_id");
        return this.jdbcTemplate.query(sql.toString(), ROW_MAPPER, args.toArray());
    }

    @Override
    public List<Course> findByTeacherId(String teacherId) {
        return this.jdbcTemplate.query(BASE_SELECT + "WHERE c.teacher_id = ? ORDER BY c.course_id", ROW_MAPPER, teacherId);
    }

    @Override
    public List<Course> findSelectedByStudentId(String studentId) {
        String sql = "SELECT DISTINCT c.course_id, c.course_name, c.credit, c.hours, c.course_type, c.semester, c.description, c.teacher_id, c.status, c.created_at, c.updated_at, t.name AS teacher_name FROM Course c JOIN Teacher t ON c.teacher_id = t.teacher_id JOIN Score sc ON sc.course_id = c.course_id WHERE sc.student_id = ? ORDER BY c.course_id";
        return this.jdbcTemplate.query(sql, ROW_MAPPER, studentId);
    }

    @Override
    public int insert(Course course) {
        String sql = "INSERT INTO Course (course_id, course_name, credit, hours, course_type, semester, description, teacher_id, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return this.jdbcTemplate.update(sql, course.getCourseId(), course.getCourseName(), course.getCredit(), course.getHours(), course.getCourseType(), course.getSemester(), course.getDescription(), course.getTeacherId(), course.getStatus());
    }

    @Override
    public int update(Course course) {
        String sql = "UPDATE Course SET course_name = ?, credit = ?, hours = ?, course_type = ?, semester = ?, description = ? WHERE course_id = ? AND teacher_id = ?";
        return this.jdbcTemplate.update(sql, course.getCourseName(), course.getCredit(), course.getHours(), course.getCourseType(), course.getSemester(), course.getDescription(), course.getCourseId(), course.getTeacherId());
    }

    @Override
    public int updateStatus(String courseId, String teacherId, int status) {
        String sql = "UPDATE Course SET status = ? WHERE course_id = ? AND teacher_id = ?";
        return this.jdbcTemplate.update(sql, status, courseId, teacherId);
    }

    @Override
    public int deleteById(String courseId) {
        return this.jdbcTemplate.update("DELETE FROM Course WHERE course_id = ?", courseId);
    }

    private void appendKeyword(StringBuilder sql, List<Object> args, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return;
        }
        sql.append("AND (c.course_name LIKE ? OR c.course_id LIKE ? OR t.name LIKE ?) ");
        String like = "%" + keyword.trim() + "%";
        args.add(like);
        args.add(like);
        args.add(like);
    }
}
