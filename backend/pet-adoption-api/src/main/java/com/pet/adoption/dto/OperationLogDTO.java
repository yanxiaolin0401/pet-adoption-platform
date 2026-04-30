package com.pet.adoption.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作日志DTO
 */
@Data
public class OperationLogDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String action;
    private String module;
    private String description;
    private String requestUrl;
    private String requestMethod;
    private String ipAddress;
    private String status;
    private String errorMsg;
    private LocalDateTime createdAt;
}
