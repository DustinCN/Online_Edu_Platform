package com.onlineedu.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class ScoreRequest {
    @NotBlank(message="学号不能为空")
    private String studentId;
    @NotBlank(message="课程号不能为空")
    private String courseId;
    @NotNull(message="分数不能为空")
    @DecimalMin(value="0.0", message="分数不能低于0")
    @DecimalMax(value="100.0", message="分数不能高于100")
    @Digits(integer=3, fraction=2, message="分数最多保留2位小数")
    private BigDecimal score;
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime examTime;
    @NotBlank(message="考试类型不能为空")
    @Pattern(regexp="期末|期中|补考|重修", message="考试类型只能是期末、期中、补考或重修")
    private String examType;
    @Size(max=255, message="评语长度不能超过255")
    private String comment;

    public String getStudentId() {
        return this.studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCourseId() {
        return this.courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public BigDecimal getScore() {
        return this.score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public LocalDateTime getExamTime() {
        return this.examTime;
    }

    public void setExamTime(LocalDateTime examTime) {
        this.examTime = examTime;
    }

    public String getExamType() {
        return this.examType;
    }

    public void setExamType(String examType) {
        this.examType = examType;
    }

    public String getComment() {
        return this.comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
