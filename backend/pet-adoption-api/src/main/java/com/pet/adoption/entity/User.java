package com.pet.adoption.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * @author sunhui
 * @since 1.0.0
 */
@Entity
@Table(name = "users")
@Data
public class User {

    /**
     * 用户ID（主键）
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户名（唯一）
     */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * 密码哈希
     */
    @Column(nullable = false)
    private String passwordHash;

    /**
     * 昵称
     */
    @Column(nullable = false, length = 50)
    private String nickname;

    /**
     * 邮箱（唯一）
     */
    @Column(unique = true, length = 100)
    private String email;

    /**
     * 手机号（唯一）
     */
    @Column(unique = true, length = 20)
    private String phone;

    /**
     * 头像URL
     */
    @Column(length = 500)
    private String avatarUrl;

    /**
     * 家庭地址
     */
    @Column(length = 200)
    private String address;

    /**
     * 领养偏好-物种（CAT/DOG/OTHER）
     */
    @Column(length = 20)
    private String preferredSpecies;

    /**
     * 领养偏好-品种
     */
    @Column(length = 100)
    private String preferredBreed;

    /**
     * 领养偏好-最小年龄
     */
    private Integer preferredMinAge;

    /**
     * 领养偏好-最大年龄
     */
    private Integer preferredMaxAge;

    /**
     * 领养偏好-性别（MALE/FEMALE/ANY）
     */
    @Column(length = 10)
    private String preferredGender;

    /**
     * 角色（USER-普通用户 ADMIN-管理员）
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Role role = Role.USER;

    /**
     * 状态（ACTIVE-启用 DISABLED-禁用）
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private UserStatus status = UserStatus.ACTIVE;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 用户角色枚举
     */
    public enum Role {
        USER,
        ADMIN
    }

    /**
     * 用户状态枚举
     */
    public enum UserStatus {
        ACTIVE,
        DISABLED
    }
}
