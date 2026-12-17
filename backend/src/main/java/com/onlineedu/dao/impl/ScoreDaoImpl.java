package com.onlineedu.dao.impl;

import com.onlineedu.dao.ScoreDao;
import com.onlineedu.entity.Score;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ScoreDaoImpl implements ScoreDao {
    private static final String BASE_SELECT = "SELECT sc.score_id, sc.student_id, sc.course_id, sc.score, sc.exam_time, sc.exam_type, sc.comment, sc.created_at, sc.updated_at, s.name AS student_name, c.course_name, c.teacher_id FROM Score sc JOIN Student s ON sc.student_id = s.student_id JOIN Course c ON sc.course_id = c.course_id ";
    private static final RowMapper<Score> ROW_MAPPER = (rs, rowNum) -> {
        Score score = new Score();
        score.setScoreId(rs.getLong("score_id"));
        score.setStudentId(rs.getString("student_id"));
        score.setCourseId(rs.getString("course_id"));
        score.setScore(rs.getBigDecimal("score"));
        Timestamp examTime = rs.getTimestamp("exam_time");
        score.setExamTime(examTime == null ? null : examTime.toLocalDateTime());
        score.setExamType(rs.getString("exam_type"));
        score.setComment(rs.getString("comment"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        score.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        score.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        score.setStudentName(rs.getString("student_name"));
        score.setCourseName(rs.getString("course_name"));
        score.setTeacherId(rs.getString("teacher_id"));
        return score;
    };
    private final JdbcTemplate jdbcTemplate;

    public ScoreDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Score> findById(Long scoreId) {
        List<Score> scores = this.jdbcTemplate.query(BASE_SELECT + "WHERE sc.score_id = ?", ROW_MAPPER, scoreId);
        return scores.stream().findFirst();
    }

    @Override
    public Optional<Score> findByStudentCourseType(String studentId, String courseId, String examType) {
        List<Score> scores = this.jdbcTemplate.query(BASE_SELECT + "WHERE sc.student_id = ? AND sc.course_id = ? AND sc.exam_type = ?", ROW_MAPPER, studentId, courseId, examType);
        return scores.stream().findFirst();
    }

    @Override
    public List<Score> findByStudentId(String studentId) {
        return this.jdbcTemplate.query(BASE_SELECT + "WHERE sc.student_id = ? ORDER BY sc.course_id, sc.exam_time", ROW_MAPPER, studentId);
    }

    @Override
    public List<Score> findByCourseId(String courseId) {
        return this.jdbcTemplate.query(BASE_SELECT + "WHERE sc.course_id = ? ORDER BY sc.score IS NULL, sc.score DESC", ROW_MAPPER, courseId);
    }

    @Override
    public List<Score> findByStudentIdAndCourseId(String studentId, String courseId) {
        return this.jdbcTemplate.query(BASE_SELECT + "WHERE sc.student_id = ? AND sc.course_id = ? ORDER BY sc.exam_time, sc.exam_type", ROW_MAPPER, studentId, courseId);
    }

    @Override
    public boolean existsSelection(String studentId, String courseId) {
        Integer count = this.jdbcTemplate.queryForObject("SELECT COUNT(1) FROM Score WHERE student_id = ? AND course_id = ?", Integer.class, studentId, courseId);
        return count != null && count > 0;
    }

    @Override
    public Long insert(Score score) {
        String sql = "INSERT INTO Score (student_id, course_id, score, exam_time, exam_type, comment) VALUES (?, ?, ?, ?, ?, ?)";
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        this.jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[] {"score_id"});
            ps.setString(1, score.getStudentId());
            ps.setString(2, score.getCourseId());
            ps.setObject(3, score.getScore());
            ps.setObject(4, score.getExamTime());
            ps.setString(5, score.getExamType());
            ps.setString(6, score.getComment());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key == null ? null : Long.valueOf(key.longValue());
    }

    @Override
    public int updateScore(Long scoreId, BigDecimal score, LocalDateTime examTime, String comment) {
        String sql = "UPDATE Score SET score = ?, exam_time = ?, comment = ? WHERE score_id = ?";
        return this.jdbcTemplate.update(sql, score, examTime, comment, scoreId);
    }

    @Override
    public int updateScoreByStudentCourseType(String studentId, String courseId, String examType, BigDecimal score, LocalDateTime examTime, String comment) {
        String sql = "UPDATE Score SET score = ?, exam_time = ?, comment = ? WHERE student_id = ? AND course_id = ? AND exam_type = ?";
        return this.jdbcTemplate.update(sql, score, examTime, comment, studentId, courseId, examType);
    }

    @Override
    public int deleteById(Long scoreId) {
        return this.jdbcTemplate.update("DELETE FROM Score WHERE score_id = ?", scoreId);
    }

    @Override
    public int countByCourse(String courseId) {
        Integer count = this.jdbcTemplate.queryForObject("SELECT COUNT(1) FROM Score WHERE course_id = ?", Integer.class, courseId);
        return count == null ? 0 : count;
    }
}
