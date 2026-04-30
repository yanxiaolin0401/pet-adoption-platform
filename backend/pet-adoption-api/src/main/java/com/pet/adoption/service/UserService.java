package com.pet.adoption.service;

import com.pet.adoption.dto.request.LoginRequest;
import com.pet.adoption.dto.request.RegisterRequest;
import com.pet.adoption.dto.request.UserUpdateRequest;
import com.pet.adoption.dto.response.LoginResponse;
import com.pet.adoption.dto.response.UserResponse;
import com.pet.adoption.dto.UserPreferenceDTO;
import com.pet.adoption.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 用户服务接口
 *
 * @author sunhui
 * @since 1.0.0
 */
public interface UserService {

    // ==================== 认证相关 ====================

    /**
     * 用户注册
     */
    UserResponse register(RegisterRequest request);

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 获取当前用户信息
     */
    UserResponse getUserInfo(Long userId);

    /**
     * 根据用户名查找用户
     */
    User findByUsername(String username);

    /**
     * 检查用户名是否已存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否已存在
     */
    boolean existsByEmail(String email);

    /**
     * 检查手机号是否已存在
     */
    boolean existsByPhone(String phone);

    // ==================== 个人中心 ====================

    /**
     * 更新个人信息
     */
    UserResponse updateProfile(Long userId, UserUpdateRequest request);

    /**
     * 修改密码
     */
    void changePassword(Long userId, Object passwordRequest);

    /**
     * 获取我的收藏
     */
    Page<?> getFavorites(Long userId, Pageable pageable);

    /**
     * 获取我的帖子
     */
    Page<?> getMyPosts(Long userId, Pageable pageable);

    /**
     * 获取领养偏好
     */
    UserPreferenceDTO getPreference(Long userId);

    /**
     * 更新领养偏好
     */
    void updatePreference(Long userId, UserPreferenceDTO preferenceDTO);

    // ==================== 管理员功能 ====================

    /**
     * 获取用户列表（管理员）
     */
    Page<UserResponse> getUserList(String role, String status, String keyword, Pageable pageable);

    /**
     * 更新用户状态（管理员）
     */
    void updateUserStatus(Long userId, String status);

    /**
     * 删除用户（管理员）
     */
    void deleteUser(Long userId);

    /**
     * 重置用户密码（管理员）
     */
    void resetPassword(Long userId);
}
