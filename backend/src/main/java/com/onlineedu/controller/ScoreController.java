package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.common.Role;
import com.onlineedu.dto.ScoreRequest;
import com.onlineedu.dto.ScoreUpdateRequest;
import com.onlineedu.entity.Score;
import com.onlineedu.security.LoginUser;
import com.onlineedu.security.RequireRole;
import com.onlineedu.service.ScoreService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scores")
@Validated
public class ScoreController {
    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @PostMapping
    @RequireRole(Role.TEACHER)
    public Result<Score> record(@RequestAttribute("loginUser") LoginUser user, @Valid @RequestBody ScoreRequest request) {
        return Result.ok(this.scoreService.record(user, request));
    }

    @PutMapping(value={"/{scoreId}"})
    @RequireRole(Role.TEACHER)
    public Result<Score> update(@RequestAttribute("loginUser") LoginUser user, @PathVariable Long scoreId, @Valid @RequestBody ScoreUpdateRequest request) {
        return Result.ok(this.scoreService.update(user, scoreId, request));
    }

    @DeleteMapping(value={"/{scoreId}"})
    @RequireRole(Role.TEACHER)
    public Result<Void> delete(@RequestAttribute("loginUser") LoginUser user, @PathVariable Long scoreId) {
        this.scoreService.delete(user, scoreId);
        return Result.ok();
    }

    @GetMapping("/mine")
    @RequireRole(Role.STUDENT)
    public Result<List<Score>> myTranscript(@RequestAttribute("loginUser") LoginUser user) {
        return Result.ok(this.scoreService.studentTranscript(user));
    }

    @GetMapping(value={"/course/{courseId}"})
    @RequireRole(Role.TEACHER)
    public Result<List<Score>> courseScores(@RequestAttribute("loginUser") LoginUser user, @PathVariable String courseId) {
        return Result.ok(this.scoreService.courseScores(user, courseId));
    }

    @GetMapping(value={"/student/{studentId}/course/{courseId}"})
    public Result<List<Score>> studentCourseScores(@RequestAttribute("loginUser") LoginUser user, @PathVariable String studentId, @PathVariable String courseId) {
        return Result.ok(this.scoreService.studentCourseScores(user, studentId, courseId));
    }
}
