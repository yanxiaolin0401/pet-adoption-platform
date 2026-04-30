package com.pet.adoption.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 志愿活动报名DTO
 */
@Data
public class VolunteerRegistrationDTO {

    private Long id;
    private Long articleId;
    private String articleTitle;
    private Long userId;
    private String userName;
    private String userPhone;
    private String contactPhone;
    private String remark;
    private String status;
    private LocalDateTime createdAt;

    /**
     * 报名请求
     */
    @Data
    public static class RegisterRequest {
        private Long articleId;
        private String contactPhone;
        private String remark;
    }
}