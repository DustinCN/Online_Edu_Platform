package com.onlineedu.service.impl;

import com.onlineedu.common.BusinessException;
import com.onlineedu.common.Role;
import com.onlineedu.dao.CourseDao;
import com.onlineedu.dao.ScoreDao;
import com.onlineedu.dao.StudentDao;
import com.onlineedu.dto.ScoreRequest;
import com.onlineedu.dto.ScoreUpdateRequest;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.Score;
import com.onlineedu.security.LoginUser;
import com.onlineedu.service.ScoreService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScoreServiceImpl implements ScoreService {
    private static final BigDecimal MIN_SCORE = BigDecimal.ZERO;
    private static final BigDecimal MAX_SCORE = new BigDecimal("100");
    private final ScoreDao scoreDao;
    private final CourseDao courseDao;
    private final StudentDao studentDao;

    public ScoreServiceImpl(ScoreDao scoreDao, CourseDao courseDao, StudentDao studentDao) {
        this.scoreDao = scoreDao;
        this.courseDao = courseDao;
        this.studentDao = studentDao;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Score record(LoginUser teacher, ScoreRequest request) {
        this.requireTeacher(teacher);
        Course course = this.courseDao.findById(request.getCourseId()).orElseThrow(() -> BusinessException.notFound("课程不存在"));
        this.assertOwner(course, teacher);
        if (!this.studentDao.existsByAccount(request.getStudentId())) {
            throw BusinessException.badRequest("学生不存在");
        }
        this.validateScore(request.getScore());
        boolean existed = this.scoreDao.findByStudentCourseType(request.getStudentId(), request.getCourseId(), request.getExamType()).isPresent();
        if (existed) {
            this.scoreDao.updateScoreByStudentCourseType(request.getStudentId(), request.getCourseId(), request.getExamType(), request.getScore(), request.getExamTime(), request.getComment());
        } else {
            Score score = new Score();
            score.setStudentId(request.getStudentId());
            score.setCourseId(request.getCourseId());
            score.setScore(request.getScore());
            score.setExamTime(request.getExamTime());
            score.setExamType(request.getExamType());
            score.setComment(request.getComment());
            this.scoreDao.insert(score);
        }
        return this.scoreDao.findByStudentCourseType(request.getStudentId(), request.getCourseId(), request.getExamType()).orElseThrow(() -> BusinessException.notFound("成绩记录保存失败"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Score update(LoginUser teacher, Long scoreId, ScoreUpdateRequest request) {
        this.requireTeacher(teacher);
        Score existing = this.scoreDao.findById(scoreId).orElseThrow(() -> BusinessException.notFound("成绩记录不存在"));
        Course course = this.courseDao.findById(existing.getCourseId()).orElseThrow(() -> BusinessException.notFound("课程不存在"));
        this.assertOwner(course, teacher);
        this.validateScore(request.getScore());
        this.scoreDao.updateScore(scoreId, request.getScore(), request.getExamTime(), request.getComment());
        return this.scoreDao.findById(scoreId).orElseThrow(() -> BusinessException.notFound("成绩记录不存在"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(LoginUser teacher, Long scoreId) {
        this.requireTeacher(teacher);
        Score existing = this.scoreDao.findById(scoreId).orElseThrow(() -> BusinessException.notFound("成绩记录不存在"));
        Course course = this.courseDao.findById(existing.getCourseId()).orElseThrow(() -> BusinessException.notFound("课程不存在"));
        this.assertOwner(course, teacher);
        this.scoreDao.deleteById(scoreId);
    }

    @Override
    public List<Score> studentTranscript(LoginUser student) {
        if (student == null || student.getRole() != Role.STUDENT) {
            throw BusinessException.forbidden("仅学生账号可查询本人成绩单");
        }
        return this.scoreDao.findByStudentId(student.getUserId());
    }

    @Override
    public List<Score> courseScores(LoginUser teacher, String courseId) {
        this.requireTeacher(teacher);
        Course course = this.courseDao.findById(courseId).orElseThrow(() -> BusinessException.notFound("课程不存在"));
        this.assertOwner(course, teacher);
        return this.scoreDao.findByCourseId(courseId);
    }

    @Override
    public List<Score> studentCourseScores(LoginUser user, String studentId, String courseId) {
        if (user == null) {
            throw BusinessException.unauthorized("请先登录");
        }
        if (user.getRole() == Role.STUDENT) {
            if (!user.getUserId().equals(studentId)) {
                throw BusinessException.forbidden("学生只能查询本人成绩");
            }
        } else if (user.getRole() == Role.TEACHER) {
            Course course = this.courseDao.findById(courseId).orElseThrow(() -> BusinessException.notFound("课程不存在"));
            this.assertOwner(course, user);
        } else {
            throw BusinessException.forbidden("无权查询该成绩");
        }
        return this.scoreDao.findByStudentIdAndCourseId(studentId, courseId);
    }

    private void requireTeacher(LoginUser user) {
        if (user == null || user.getRole() != Role.TEACHER) {
            throw BusinessException.forbidden("仅教师账号可管理成绩");
        }
    }

    private void assertOwner(Course course, LoginUser teacher) {
        if (!course.getTeacherId().equals(teacher.getUserId())) {
            throw BusinessException.forbidden("只能录入或修改本人授课课程的成绩");
        }
    }

    private void validateScore(BigDecimal score) {
        if (score == null || score.compareTo(MIN_SCORE) < 0 || score.compareTo(MAX_SCORE) > 0) {
            throw BusinessException.badRequest("分数必须在0~100之间");
        }
    }
}
