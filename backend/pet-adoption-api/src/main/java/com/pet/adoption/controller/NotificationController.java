package com.pet.adoption.controller;

import com.pet.adoption.dto.NotificationDTO;
import com.pet.adoption.service.NotificationService;
import com.pet.adoption.util.Result;
import com.pet.adoption.interceptor.JwtInterceptor;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息通知控制器
 * 提供通知列表、未读数、标记已读等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 获取通知列表
     *
     * @param page 页码
     * @param size 每页数量
     * @return 通知列表
     */
    @GetMapping
    public Result<Map<String, Object>> getList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = JwtInterceptor.getCurrentUserId();
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<NotificationDTO> pageResult = notificationService.getByUserId(userId, pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResult.getContent());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("totalElements", pageResult.getTotalElements());
        result.put("currentPage", page);
        return Result.success(result);
    }

    /**
     * 获取未读通知数量
     *
     * @return 未读数量
     */
    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount() {
        Long userId = JwtInterceptor.getCurrentUserId();
        long count = notificationService.countUnread(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("unreadCount", count);
        return Result.success(result);
    }

    /**
     * 标记单条通知已读
     *
     * @param id 通知ID
     */
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        Long userId = JwtInterceptor.getCurrentUserId();
        notificationService.markAsRead(id, userId);
        return Result.success(null);
    }

    /**
     * 标记所有通知已读
     */
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = JwtInterceptor.getCurrentUserId();
        notificationService.markAllAsRead(userId);
        return Result.success(null);
    }
}