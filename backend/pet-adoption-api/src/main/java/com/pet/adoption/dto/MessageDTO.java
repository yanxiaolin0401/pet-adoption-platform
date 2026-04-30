package com.pet.adoption.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 私信DTO
 */
@Data
public class MessageDTO {

    private Long id;
    private Long senderId;
    private String senderName;
    private String senderAvatar;
    private Long receiverId;
    private String receiverName;
    private String content;
    private Boolean isRead;
    private LocalDateTime createdAt;

    /**
     * 聊天会话摘要
     */
    @Data
    public static class ConversationDTO {
        private Long userId;          // 对方用户ID
        private String userName;      // 对方用户名
        private String userAvatar;    // 对方头像
        private String lastMessage;   // 最后一条消息
        private LocalDateTime lastTime; // 最后消息时间
        private Long unreadCount;     // 未读消息数
    }
}
