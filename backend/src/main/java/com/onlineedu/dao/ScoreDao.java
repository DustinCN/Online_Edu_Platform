package com.onlineedu.dao;

import com.onlineedu.entity.Score;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ScoreDao {
    Optional<Score> findById(Long scoreId);

    Optional<Score> findByStudentCourseType(String studentId, String courseId, String examType);

    List<Score> findByStudentId(String studentId);

    List<Score> findByCourseId(String courseId);

    List<Score> findByStudentIdAndCourseId(String studentId, String courseId);

    boolean existsSelection(String studentId, String courseId);

    Long insert(Score score);

    int updateScore(Long scoreId, BigDecimal score, LocalDateTime examTime, String comment);

    int updateScoreByStudentCourseType(String studentId, String courseId, String examType, BigDecimal score, LocalDateTime examTime, String comment);

    int deleteById(Long scoreId);

    int countByCourse(String courseId);
}
