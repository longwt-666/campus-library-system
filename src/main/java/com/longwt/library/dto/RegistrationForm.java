package com.longwt.library.dto;

import jakarta.validation.constraints.*;

public class RegistrationForm {
    @NotBlank(message = "请输入用户名")
    @Pattern(regexp = "^[a-zA-Z0-9_]{4,20}$", message = "用户名须为4—20位字母、数字或下划线")
    private String username;
    @NotBlank(message = "请输入姓名") @Size(max = 30, message = "姓名不能超过30个字符")
    private String displayName;
    @NotBlank(message = "请输入邮箱") @Email(message = "邮箱格式不正确") @Size(max = 120)
    private String email;
    @NotBlank(message = "请输入密码") @Size(min = 8, max = 64, message = "密码长度须为8—64位")
    private String password;
    @NotBlank(message = "请再次输入密码")
    private String confirmPassword;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
