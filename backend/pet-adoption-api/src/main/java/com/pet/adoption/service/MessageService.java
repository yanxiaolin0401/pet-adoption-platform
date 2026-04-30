package com.pet.adoption.service;

import com.pet.adoption.dto.MessageDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 私信服务接口
 */
public interface MessageService {

    /**
     * 发送私信
     */
    MessageDTO sendMessage(Long senderId, Long receiverId, String content);

    /**
     * 获取与某用户的聊天记录
     */
    List<MessageDTO> getConversation(Long userId, Long otherUserId);

    /**
     * 获取聊天列表
     */
    List<MessageDTO.ConversationDTO> getConversations(Long userId);

    /**
     * 获取未读消息数量
     */
    long getUnreadCount(Long userId);

    /**
     * 标记消息已读
     */
    void markAsRead(Long userId, Long otherUserId);
}
