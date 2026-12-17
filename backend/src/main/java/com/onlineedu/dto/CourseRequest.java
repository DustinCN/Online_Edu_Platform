package com.onlineedu.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class CourseRequest {
    @NotBlank(message="课程号不能为空")
    @Pattern(regexp="^[0-9A-Za-z-]{2,20}$", message="课程号必须为2-20位字母、数字或短横线")
    private String courseId;
    @NotBlank(message="课程名称不能为空")
    @Size(max=100, message="课程名称长度不能超过100")
    private String courseName;
    @NotNull(message="学分不能为空")
    @DecimalMin(value="0.5", message="学分必须大于等于0.5")
    @DecimalMax(value="20.0", message="学分不能超过20")
    @Digits(integer=2, fraction=1, message="学分最多保留1位小数")
    private BigDecimal credit;
    @NotNull(message="学时不能为空")
    @Min(value=1L, message="学时必须大于0")
    @Max(value=500L, message="学时不能超过500")
    private Integer hours;
    @NotBlank(message="课程类型不能为空")
    @Pattern(regexp="必修|选修|实践", message="课程类型只能是必修、选修或实践")
    private String courseType;
    @NotBlank(message="开课学期不能为空")
    @Size(max=20, message="开课学期长度不能超过20")
    private String semester;
    @Size(max=2000, message="课程简介长度不能超过2000")
    private String description;

    public String getCourseId() {
        return this.courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return this.courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public BigDecimal getCredit() {
        return this.credit;
    }

    public void setCredit(BigDecimal credit) {
        this.credit = credit;
    }

    public Integer getHours() {
        return this.hours;
    }

    public void setHours(Integer hours) {
        this.hours = hours;
    }

    public String getCourseType() {
        return this.courseType;
    }

    public void setCourseType(String courseType) {
        this.courseType = courseType;
    }

    public String getSemester() {
        return this.semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
