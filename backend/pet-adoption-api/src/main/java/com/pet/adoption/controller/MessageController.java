package com.pet.adoption.controller;

import com.pet.adoption.dto.MessageDTO;
import com.pet.adoption.service.MessageService;
import com.pet.adoption.util.Result;
import com.pet.adoption.interceptor.JwtInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 私信控制器
 * 提供私信发送、聊天列表、聊天记录等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * 发送私信
     */
    @PostMapping("/messages")
    public Result<MessageDTO> sendMessage(HttpServletRequest request,
                                           @RequestBody Map<String, Object> body) {
        Long senderId = JwtInterceptor.getCurrentUserId();
        Long receiverId = Long.parseLong(body.get("receiverId").toString());
        String content = body.get("content").toString();

        MessageDTO result = messageService.sendMessage(senderId, receiverId, content);
        return Result.success(result);
    }

    /**
     * 获取聊天列表
     */
    @GetMapping("/messages/conversations")
    public Result<List<MessageDTO.ConversationDTO>> getConversations(HttpServletRequest request) {
        Long userId = JwtInterceptor.getCurrentUserId();
        List<MessageDTO.ConversationDTO> result = messageService.getConversations(userId);
        return Result.success(result);
    }

    /**
     * 获取与某用户的聊天记录
     */
    @GetMapping("/messages/conversation/{userId}")
    public Result<List<MessageDTO>> getConversation(HttpServletRequest request,
                                                      @PathVariable Long userId) {
        Long currentUserId = JwtInterceptor.getCurrentUserId();
        List<MessageDTO> result = messageService.getConversation(currentUserId, userId);
        // 标记已读
        messageService.markAsRead(currentUserId, userId);
        return Result.success(result);
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/messages/unread")
    public Result<Long> getUnreadCount(HttpServletRequest request) {
        Long userId = JwtInterceptor.getCurrentUserId();
        long count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }

    /**
     * 标记消息已读
     */
    @PostMapping("/messages/read/{userId}")
    public Result<Void> markAsRead(HttpServletRequest request, @PathVariable Long userId) {
        Long currentUserId = JwtInterceptor.getCurrentUserId();
        messageService.markAsRead(currentUserId, userId);
        return Result.success(null);
    }
}