package com.pet.adoption.dto;

import com.pet.adoption.entity.Consultation.ConsultType;
import com.pet.adoption.entity.Consultation.ConsultStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConsultationDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String userPhone;
    private ConsultType consultType;
    private String content;
    private ConsultStatus status;
    private Long handlerId;
    private String handlerName;
    private String replyContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}