package com.pet.adoption.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 登录响应DTO
 *
 * @author sunhui
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /**
     * 访问令牌
     */
    private String token;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatarUrl;

    /**
     * 角色
     */
    private String role;

    /**
     * Token过期时间（时间戳）
     */
    private Long expiresAt;

    /**
     * 创建登录响应
     *
     * @param token      JWT Token
     * @param userId     用户ID
     * @param username   用户名
     * @param nickname   昵称
     * @param avatarUrl  头像URL
     * @param role       角色
     * @param expiration 过期时间（毫秒）
     * @return LoginResponse
     */
    public static LoginResponse create(String token, Long userId, String username,
                                       String nickname, String avatarUrl, String role,
                                       Long expiration) {
        return new LoginResponse(
                token,
                userId,
                username,
                nickname,
                avatarUrl,
                role,
                System.currentTimeMillis() + expiration
        );
    }
}
