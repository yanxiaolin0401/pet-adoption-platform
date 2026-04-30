package com.pet.adoption.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户更新请求DTO
 *
 * @author sunhui
 * @since 1.0.0
 */
@Data
public class UserUpdateRequest {

    /**
     * 昵称
     */
    @Size(max = 50, message = "昵称不能超过50个字符")
    private String nickname;

    /**
     * 手机号
     */
    @Size(max = 20, message = "手机号格式不正确")
    private String phone;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱不能超过100个字符")
    private String email;

    /**
     * 家庭地址
     */
    @Size(max = 200, message = "地址不能超过200个字符")
    private String address;

    /**
     * 头像URL
     */
    @Size(max = 500, message = "头像URL不能超过500个字符")
    private String avatarUrl;
}
