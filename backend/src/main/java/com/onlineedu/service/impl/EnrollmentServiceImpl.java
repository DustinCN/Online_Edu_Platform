package com.onlineedu.service.impl;

import com.onlineedu.common.BusinessException;
import com.onlineedu.common.Role;
import com.onlineedu.dao.CourseDao;
import com.onlineedu.dao.ScoreDao;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.Score;
import com.onlineedu.security.LoginUser;
import com.onlineedu.service.EnrollmentService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {
    private static final String DEFAULT_EXAM_TYPE = "期末";
    private final CourseDao courseDao;
    private final ScoreDao scoreDao;

    public EnrollmentServiceImpl(CourseDao courseDao, ScoreDao scoreDao) {
        this.courseDao = courseDao;
        this.scoreDao = scoreDao;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enroll(LoginUser student, String courseId) {
        this.requireStudent(student);
        Course course = this.courseDao.findById(courseId).orElseThrow(() -> BusinessException.notFound("课程不存在"));
        if (course.getStatus() == null || course.getStatus() != 1) {
            throw BusinessException.badRequest("课程已下架，无法选课");
        }
        if (this.scoreDao.existsSelection(student.getUserId(), courseId)) {
            throw BusinessException.badRequest("您已选过该课程，请勿重复选课");
        }
        Score enrollment = new Score();
        enrollment.setStudentId(student.getUserId());
        enrollment.setCourseId(courseId);
        enrollment.setScore(null);
        enrollment.setExamTime(null);
        enrollment.setExamType(DEFAULT_EXAM_TYPE);
        enrollment.setComment(null);
        this.scoreDao.insert(enrollment);
    }

    @Override
    public List<Course> listMyCourses(LoginUser student) {
        this.requireStudent(student);
        return this.courseDao.findSelectedByStudentId(student.getUserId());
    }

    private void requireStudent(LoginUser user) {
        if (user == null || user.getRole() != Role.STUDENT) {
            throw BusinessException.forbidden("仅学生账号可选课或查询本人选课");
        }
    }
}
