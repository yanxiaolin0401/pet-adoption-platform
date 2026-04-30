package com.pet.adoption.dto;

import com.pet.adoption.entity.Complaint.ComplaintType;
import com.pet.adoption.entity.Complaint.ComplaintStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ComplaintDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String userPhone;
    private ComplaintType complaintType;
    private String content;
    private ComplaintStatus status;
    private Long handlerId;
    private String handlerName;
    private String replyContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}