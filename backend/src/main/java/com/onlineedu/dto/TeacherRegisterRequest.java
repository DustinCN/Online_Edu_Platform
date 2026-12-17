package com.onlineedu.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class TeacherRegisterRequest {
    @NotBlank(message="工号不能为空")
    @Pattern(regexp="^[0-9A-Za-z]{2,20}$", message="工号必须为2-20位字母或数字")
    private String teacherId;
    @NotBlank(message="姓名不能为空")
    @Size(max=50, message="姓名长度不能超过50")
    private String name;
    @NotBlank(message="性别不能为空")
    @Pattern(regexp="男|女|其他", message="性别只能是男、女或其他")
    private String gender;
    @Size(max=50, message="职称长度不能超过50")
    private String title;
    @Size(max=20, message="手机号长度不能超过20")
    private String phone;
    @Email(message="邮箱格式不正确")
    @Size(max=100, message="邮箱长度不能超过100")
    private String email;
    @NotBlank(message="所属院系不能为空")
    @Size(max=100, message="院系长度不能超过100")
    private String department;
    @NotBlank(message="密码不能为空")
    @Size(min=6, max=32, message="密码长度必须为6-32位")
    private String password;

    public String getTeacherId() {
        return this.teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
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

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getDepartment() {
        return this.department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
