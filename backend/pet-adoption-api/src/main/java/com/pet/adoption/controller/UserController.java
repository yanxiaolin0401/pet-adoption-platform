package com.pet.adoption.controller;

import com.pet.adoption.dto.request.LoginRequest;
import com.pet.adoption.dto.request.RegisterRequest;
import com.pet.adoption.dto.request.UserUpdateRequest;
import com.pet.adoption.dto.response.LoginResponse;
import com.pet.adoption.dto.response.UserResponse;
import com.pet.adoption.dto.UserPreferenceDTO;
import com.pet.adoption.entity.User;
import com.pet.adoption.service.UserService;
import com.pet.adoption.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    // ==================== 认证相关 ====================

    /**
     * 用户注册
     */
    @PostMapping("/auth/register")
    public Result<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    /**
     * 用户登录
     */
    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/auth/info")
    public Result<UserResponse> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getUserInfo(userId));
    }

    /**
     * 退出登录
     */
    @PostMapping("/auth/logout")
    public Result<Void> logout() {
        return Result.success("退出成功");
    }

    // ==================== 个人中心 ====================

    /**
     * 获取个人信息
     */
    @GetMapping("/user/profile")
    public Result<UserResponse> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getUserInfo(userId));
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/user/profile")
    public Result<UserResponse> updateProfile(HttpServletRequest request, @RequestBody UserUpdateRequest updateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.updateProfile(userId, updateRequest));
    }

    /**
     * 修改密码
     */
    @PutMapping("/user/password")
    public Result<Void> changePassword(HttpServletRequest request, @RequestBody PasswordChangeRequest passwordRequest) {
        Long userId = (Long) request.getAttribute("userId");
        userService.changePassword(userId, passwordRequest);
        return Result.success("密码修改成功");
    }

    /**
     * 获取我的收藏
     */
    @GetMapping("/user/favorites")
    public Result<Page<?>> getFavorites(HttpServletRequest request,
                                        @RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        Pageable pageable = PageRequest.of(page - 1, size);
        return Result.success(userService.getFavorites(userId, pageable));
    }

    /**
     * 获取我的帖子
     */
    @GetMapping("/user/posts")
    public Result<Page<?>> getMyPosts(HttpServletRequest request,
                                      @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        Pageable pageable = PageRequest.of(page - 1, size);
        return Result.success(userService.getMyPosts(userId, pageable));
    }

    /**
     * 获取领养偏好
     */
    @GetMapping("/user/preference")
    public Result<UserPreferenceDTO> getPreference(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getPreference(userId));
    }

    /**
     * 更新领养偏好
     */
    @PutMapping("/user/preference")
    public Result<Void> updatePreference(HttpServletRequest request, @RequestBody UserPreferenceDTO preferenceDTO) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePreference(userId, preferenceDTO);
        return Result.success("偏好设置已保存");
    }

    // ==================== 管理员接口 ====================

    /**
     * 用户列表（管理员）
     */
    @GetMapping("/admin/users")
    public Result<Page<UserResponse>> getUserList(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return Result.success(userService.getUserList(role, status, keyword, pageable));
    }

    /**
     * 更新用户状态（管理员）
     */
    @PutMapping("/admin/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestBody StatusRequest statusRequest) {
        userService.updateUserStatus(id, statusRequest.getStatus());
        return Result.success("状态更新成功");
    }

    /**
     * 删除用户（管理员）
     */
    @DeleteMapping("/admin/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功");
    }

    /**
     * 重置用户密码（管理员）
     */
    @PutMapping("/admin/users/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("密码已重置");
    }

    // ==================== 内部类 ====================

    /**
     * 修改密码请求
     */
    public static class PasswordChangeRequest {
        private String oldPassword;
        private String newPassword;
        private String confirmPassword;

        public String getOldPassword() { return oldPassword; }
        public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    }

    /**
     * 状态请求
     */
    public static class StatusRequest {
        private String status;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}
