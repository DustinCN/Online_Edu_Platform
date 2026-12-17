package com.onlineedu.dto;

import javax.validation.constraints.NotBlank;

public class EnrollmentRequest {
    @NotBlank(message="课程号不能为空")
    private String courseId;

    public String getCourseId() {
        return this.courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
}
