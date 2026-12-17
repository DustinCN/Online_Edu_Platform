package com.onlineedu.service.impl;

import com.onlineedu.common.BusinessException;
import com.onlineedu.common.Role;
import com.onlineedu.dao.CourseDao;
import com.onlineedu.dao.ScoreDao;
import com.onlineedu.dto.CourseRequest;
import com.onlineedu.entity.Course;
import com.onlineedu.security.LoginUser;
import com.onlineedu.service.CourseService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseServiceImpl implements CourseService {
    private final CourseDao courseDao;
    private final ScoreDao scoreDao;

    public CourseServiceImpl(CourseDao courseDao, ScoreDao scoreDao) {
        this.courseDao = courseDao;
        this.scoreDao = scoreDao;
    }

    @Override
    public List<Course> listOpenCourses(String keyword) {
        return this.courseDao.findOpenCourses(keyword);
    }

    @Override
    public Course getVisibleCourse(String courseId, LoginUser user) {
        Course course = getById(courseId);
        if (Integer.valueOf(1).equals(course.getStatus())) {
            return course;
        }
        if (user != null && user.getRole() == Role.TEACHER && course.getTeacherId().equals(user.getUserId())) {
            return course;
        }
        if (user != null && user.getRole() == Role.STUDENT && scoreDao.existsSelection(user.getUserId(), courseId)) {
            return course;
        }
        throw BusinessException.notFound("课程不存在");
    }

    private Course getById(String courseId) {
        return this.courseDao.findById(courseId).orElseThrow(() -> BusinessException.notFound("课程不存在"));
    }

    @Override
    public List<Course> listTeachingCourses(LoginUser teacher) {
        this.requireTeacher(teacher);
        return this.courseDao.findByTeacherId(teacher.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Course create(LoginUser teacher, CourseRequest request) {
        this.requireTeacher(teacher);
        String courseId = request.getCourseId().trim();
        if (this.courseDao.existsById(courseId)) {
            throw BusinessException.badRequest("课程号已存在");
        }
        Course course = this.toCourse(request);
        course.setCourseId(courseId);
        course.setTeacherId(teacher.getUserId());
        course.setStatus(1);
        this.courseDao.insert(course);
        return this.getById(courseId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Course update(LoginUser teacher, String courseId, CourseRequest request) {
        this.requireTeacher(teacher);
        Course existing = this.getById(courseId);
        this.assertOwner(existing, teacher);
        if (request.getCourseId() != null && !request.getCourseId().trim().isEmpty() && !courseId.equals(request.getCourseId().trim())) {
            throw BusinessException.badRequest("请求体课程号与路径课程号不一致");
        }
        Course update = this.toCourse(request);
        update.setCourseId(courseId);
        update.setTeacherId(existing.getTeacherId());
        int affected = this.courseDao.update(update);
        if (affected == 0) {
            throw BusinessException.forbidden("课程不存在或无权修改");
        }
        return this.getById(courseId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(LoginUser teacher, String courseId, int status) {
        this.requireTeacher(teacher);
        if (status != 0 && status != 1) {
            throw BusinessException.badRequest("课程状态只能是0（下架）或1（开放）");
        }
        Course existing = this.getById(courseId);
        this.assertOwner(existing, teacher);
        int affected = this.courseDao.updateStatus(courseId, teacher.getUserId(), status);
        if (affected == 0) {
            throw BusinessException.forbidden("课程不存在或无权操作");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(LoginUser teacher, String courseId) {
        this.requireTeacher(teacher);
        Course existing = this.getById(courseId);
        this.assertOwner(existing, teacher);
        int selectionCount = this.scoreDao.countByCourse(courseId);
        if (selectionCount > 0) {
            throw BusinessException.badRequest("该课程已有学生选课或成绩记录，无法删除，请改为下架");
        }
        this.courseDao.deleteById(courseId);
    }

    private Course toCourse(CourseRequest request) {
        Course course = new Course();
        course.setCourseName(request.getCourseName().trim());
        course.setCredit(request.getCredit());
        course.setHours(request.getHours());
        course.setCourseType(request.getCourseType());
        course.setSemester(request.getSemester().trim());
        course.setDescription(this.emptyToNull(request.getDescription()));
        return course;
    }

    private void requireTeacher(LoginUser user) {
        if (user == null || user.getRole() != Role.TEACHER) {
            throw BusinessException.forbidden("仅教师账号可执行课程管理操作");
        }
    }

    private void assertOwner(Course course, LoginUser teacher) {
        if (!course.getTeacherId().equals(teacher.getUserId())) {
            throw BusinessException.forbidden("只能操作本人授课的课程");
        }
    }

    private String emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
