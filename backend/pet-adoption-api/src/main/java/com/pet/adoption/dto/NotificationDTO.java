package com.pet.adoption.dto;

import com.pet.adoption.entity.Notification.NotificationType;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationDTO {
    private Long id;
    private String title;
    private String content;
    private NotificationType notificationType;
    private Long referenceId;
    private Boolean isRead;
    private LocalDateTime createdAt;
}