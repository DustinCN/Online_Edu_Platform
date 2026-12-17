package com.onlineedu.dto;

import java.time.LocalDate;
import javax.validation.constraints.Email;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Past;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class StudentRegisterRequest {
    @NotBlank(message="学号不能为空")
    @Pattern(regexp="^[0-9A-Za-z]{4,20}$", message="学号必须为4-20位字母或数字")
    private String studentId;
    @NotBlank(message="姓名不能为空")
    @Size(max=50, message="姓名长度不能超过50")
    private String name;
    @NotBlank(message="性别不能为空")
    @Pattern(regexp="男|女|其他", message="性别只能是男、女或其他")
    private String gender;
    @Past(message="出生日期必须早于今天")
    private LocalDate birthDate;
    @Size(max=18, message="身份证号长度不能超过18")
    private String idCard;
    @Size(max=20, message="手机号长度不能超过20")
    private String phone;
    @Email(message="邮箱格式不正确")
    @Size(max=100, message="邮箱长度不能超过100")
    private String email;
    @NotNull(message="入学年份不能为空")
    @Min(value=2000L, message="入学年份不能早于2000")
    @Max(value=2100L, message="入学年份不合法")
    private Integer enrollYear;
    @NotBlank(message="专业不能为空")
    @Size(max=100, message="专业长度不能超过100")
    private String major;
    @NotBlank(message="班级不能为空")
    @Size(max=50, message="班级长度不能超过50")
    private String className;
    @NotBlank(message="密码不能为空")
    @Size(min=6, max=32, message="密码长度必须为6-32位")
    private String password;

    public String getStudentId() {
        return this.studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return this.gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getEnrollYear() {
        return this.enrollYear;
    }

    public void setEnrollYear(Integer enrollYear) {
        this.enrollYear = enrollYear;
    }

    public String getMajor() {
        return this.major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getClassName() {
        return this.className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
