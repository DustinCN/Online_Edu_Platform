package com.onlineedu.service.impl;

import com.onlineedu.common.BusinessException;
import com.onlineedu.common.Role;
import com.onlineedu.dao.StudentDao;
import com.onlineedu.dao.TeacherDao;
import com.onlineedu.dto.LoginRequest;
import com.onlineedu.dto.LoginResponse;
import com.onlineedu.dto.StudentRegisterRequest;
import com.onlineedu.dto.TeacherRegisterRequest;
import com.onlineedu.entity.Student;
import com.onlineedu.entity.Teacher;
import com.onlineedu.security.LoginUser;
import com.onlineedu.security.TokenStore;
import com.onlineedu.service.AuthService;
import java.time.Year;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private final StudentDao studentDao;
    private final TeacherDao teacherDao;
    private final PasswordEncoder passwordEncoder;
    private final TokenStore tokenStore;

    public AuthServiceImpl(StudentDao studentDao, TeacherDao teacherDao, PasswordEncoder passwordEncoder, TokenStore tokenStore) {
        this.studentDao = studentDao;
        this.teacherDao = teacherDao;
        this.passwordEncoder = passwordEncoder;
        this.tokenStore = tokenStore;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerStudent(StudentRegisterRequest request) {
        String account = request.getStudentId().trim();
        if (this.studentDao.existsByAccount(account) || this.teacherDao.existsByAccount(account)) {
            throw BusinessException.badRequest("账号已存在，请更换学号");
        }
        int currentYear = Year.now().getValue();
        if (request.getEnrollYear() > currentYear) {
            throw BusinessException.badRequest("入学年份不能晚于当前年份");
        }
        Student student = new Student();
        student.setStudentId(account);
        student.setName(request.getName().trim());
        student.setGender(request.getGender());
        student.setBirthDate(request.getBirthDate());
        student.setIdCard(this.emptyToNull(request.getIdCard()));
        student.setPhone(this.emptyToNull(request.getPhone()));
        student.setEmail(this.emptyToNull(request.getEmail()));
        student.setEnrollYear(request.getEnrollYear());
        student.setMajor(request.getMajor().trim());
        student.setClassName(request.getClassName().trim());
        student.setPasswordHash(this.passwordEncoder.encode(request.getPassword()));
        this.studentDao.insert(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerTeacher(TeacherRegisterRequest request) {
        String account = request.getTeacherId().trim();
        if (this.studentDao.existsByAccount(account) || this.teacherDao.existsByAccount(account)) {
            throw BusinessException.badRequest("账号已存在，请更换工号");
        }
        Teacher teacher = new Teacher();
        teacher.setTeacherId(account);
        teacher.setName(request.getName().trim());
        teacher.setGender(request.getGender());
        teacher.setTitle(this.emptyToNull(request.getTitle()));
        teacher.setPhone(this.emptyToNull(request.getPhone()));
        teacher.setEmail(this.emptyToNull(request.getEmail()));
        teacher.setDepartment(request.getDepartment().trim());
        teacher.setPasswordHash(this.passwordEncoder.encode(request.getPassword()));
        this.teacherDao.insert(teacher);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        String account = request.getAccount().trim();
        String rawPassword = request.getPassword();
        Optional<Student> student = this.studentDao.findByAccount(account);
        if (student.isPresent()) {
            if (!this.passwordMatches(rawPassword, student.get().getPasswordHash())) {
                throw invalidCredentials();
            }
            return this.issueToken(student.get().getStudentId(), student.get().getName(), Role.STUDENT);
        }
        Optional<Teacher> teacher = this.teacherDao.findByAccount(account);
        if (teacher.isPresent()) {
            if (!this.passwordMatches(rawPassword, teacher.get().getPasswordHash())) {
                throw invalidCredentials();
            }
            return this.issueToken(teacher.get().getTeacherId(), teacher.get().getName(), Role.TEACHER);
        }
        throw invalidCredentials();
    }

    private BusinessException invalidCredentials() {
        log.warn("登录失败：账号或密码错误");
        return BusinessException.unauthorized("账号或密码错误");
    }

    private LoginResponse issueToken(String userId, String name, Role role) {
        LoginUser loginUser = new LoginUser(userId, name, role);
        String token = this.tokenStore.issue(loginUser);
        return new LoginResponse(token, role.name(), userId, name);
    }

    private boolean passwordMatches(String rawPassword, String passwordHash) {
        if (passwordHash == null || passwordHash.isEmpty()) {
            return false;
        }
        try {
            return this.passwordEncoder.matches(rawPassword, passwordHash);
        }
        catch (IllegalArgumentException e) {
            return false;
        }
    }

    private String emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
