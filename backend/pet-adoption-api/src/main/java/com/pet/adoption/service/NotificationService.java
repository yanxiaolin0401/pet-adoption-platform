package com.pet.adoption.service;

import com.pet.adoption.dto.NotificationDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NotificationService {

    List<NotificationDTO> getByUserId(Long userId);

    Page<NotificationDTO> getByUserId(Long userId, Pageable pageable);

    NotificationDTO getById(Long id, Long userId);

    void markAsRead(Long id, Long userId);

    void markAllAsRead(Long userId);

    long countUnread(Long userId);

    void createNotification(Long userId, String title, String content, String type, Long referenceId);
}