package com.onlineedu.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class CourseStatusRequest {
    @NotNull(message="课程状态不能为空")
    @Min(value=0L, message="课程状态只能是0或1")
    @Max(value=1L, message="课程状态只能是0或1")
    private Integer status;

    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
