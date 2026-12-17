package com.onlineedu.service;

import com.onlineedu.dto.ScoreRequest;
import com.onlineedu.dto.ScoreUpdateRequest;
import com.onlineedu.entity.Score;
import com.onlineedu.security.LoginUser;
import java.util.List;

public interface ScoreService {
    Score record(LoginUser teacher, ScoreRequest request);

    Score update(LoginUser teacher, Long scoreId, ScoreUpdateRequest request);

    void delete(LoginUser teacher, Long scoreId);

    List<Score> studentTranscript(LoginUser student);

    List<Score> courseScores(LoginUser teacher, String courseId);

    List<Score> studentCourseScores(LoginUser user, String studentId, String courseId);
}
