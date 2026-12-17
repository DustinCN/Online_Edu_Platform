package com.onlineedu.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class ScoreUpdateRequest {
    @NotNull(message="分数不能为空")
    @DecimalMin(value="0.0", message="分数不能低于0")
    @DecimalMax(value="100.0", message="分数不能高于100")
    @Digits(integer=3, fraction=2, message="分数最多保留2位小数")
    private BigDecimal score;
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime examTime;
    @Size(max=255, message="评语长度不能超过255")
    private String comment;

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

    public String getComment() {
        return this.comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
