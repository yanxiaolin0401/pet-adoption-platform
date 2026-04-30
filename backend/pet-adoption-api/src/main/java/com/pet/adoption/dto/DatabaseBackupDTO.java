package com.pet.adoption.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数据备份DTO
 */
@Data
public class DatabaseBackupDTO {
    private Long id;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private Long operatorId;
    private String operatorName;
    private String status;
    private LocalDateTime createdAt;
}