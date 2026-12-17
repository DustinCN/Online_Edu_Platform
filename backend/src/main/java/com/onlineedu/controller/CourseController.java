package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.common.Role;
import com.onlineedu.dto.CourseRequest;
import com.onlineedu.dto.CourseStatusRequest;
import com.onlineedu.entity.Course;
import com.onlineedu.security.LoginUser;
import com.onlineedu.security.RequireRole;
import com.onlineedu.service.CourseService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
@Validated
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public Result<List<Course>> list(@RequestParam(required=false) String keyword) {
        return Result.ok(this.courseService.listOpenCourses(keyword));
    }

    @GetMapping(value={"/{courseId}"})
    public Result<Course> detail(@PathVariable String courseId,
                                 @RequestAttribute(name = "loginUser", required = false) LoginUser user) {
        return Result.ok(courseService.getVisibleCourse(courseId, user));
    }

    @GetMapping("/mine/teaching")
    @RequireRole(Role.TEACHER)
    public Result<List<Course>> myTeachingCourses(@RequestAttribute("loginUser") LoginUser user) {
        return Result.ok(this.courseService.listTeachingCourses(user));
    }

    @PostMapping
    @RequireRole(Role.TEACHER)
    public Result<Course> create(@RequestAttribute("loginUser") LoginUser user, @Valid @RequestBody CourseRequest request) {
        return Result.ok(this.courseService.create(user, request));
    }

    @PutMapping(value={"/{courseId}"})
    @RequireRole(Role.TEACHER)
    public Result<Course> update(@RequestAttribute("loginUser") LoginUser user, @PathVariable String courseId, @Valid @RequestBody CourseRequest request) {
        return Result.ok(this.courseService.update(user, courseId, request));
    }

    @PatchMapping(value={"/{courseId}/status"})
    @RequireRole(Role.TEACHER)
    public Result<Void> changeStatus(@RequestAttribute("loginUser") LoginUser user, @PathVariable String courseId, @Valid @RequestBody CourseStatusRequest request) {
        this.courseService.changeStatus(user, courseId, request.getStatus());
        return Result.ok();
    }

    @DeleteMapping(value={"/{courseId}"})
    @RequireRole(Role.TEACHER)
    public Result<Void> delete(@RequestAttribute("loginUser") LoginUser user, @PathVariable String courseId) {
        this.courseService.delete(user, courseId);
        return Result.ok();
    }
}
