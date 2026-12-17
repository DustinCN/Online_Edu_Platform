package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.common.Role;
import com.onlineedu.dto.EnrollmentRequest;
import com.onlineedu.entity.Course;
import com.onlineedu.security.LoginUser;
import com.onlineedu.security.RequireRole;
import com.onlineedu.service.EnrollmentService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enrollments")
@Validated
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @RequireRole(Role.STUDENT)
    public Result<Void> enroll(@RequestAttribute("loginUser") LoginUser user, @Valid @RequestBody EnrollmentRequest request) {
        this.enrollmentService.enroll(user, request.getCourseId());
        return Result.ok();
    }

    @GetMapping("/mine")
    @RequireRole(Role.STUDENT)
    public Result<List<Course>> myCourses(@RequestAttribute("loginUser") LoginUser user) {
        return Result.ok(this.enrollmentService.listMyCourses(user));
    }
}
