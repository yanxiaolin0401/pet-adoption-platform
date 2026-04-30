package com.pet.adoption.repository;

import com.pet.adoption.entity.PrivateMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 私信Repository接口
 */
@Repository
public interface PrivateMessageRepository extends JpaRepository<PrivateMessage, Long> {

    /**
     * 获取两个用户之间的聊天记录
     */
    @Query("SELECT m FROM PrivateMessage m JOIN FETCH m.sender JOIN FETCH m.receiver " +
           "WHERE (m.senderId = :userId1 AND m.receiverId = :userId2) OR (m.senderId = :userId2 AND m.receiverId = :userId1) " +
           "ORDER BY m.createdAt ASC")
    List<PrivateMessage> findConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    /**
     * 获取用户的聊天列表（按最新消息分组）
     */
    @Query("SELECT m FROM PrivateMessage m JOIN FETCH m.sender JOIN FETCH m.receiver " +
           "WHERE m.id IN (" +
           "  SELECT MAX(m2.id) FROM PrivateMessage m2 " +
           "  WHERE m2.senderId = :userId OR m2.receiverId = :userId " +
           "  GROUP BY CASE WHEN m2.senderId = :userId THEN m2.receiverId ELSE m2.senderId END" +
           ") ORDER BY m.createdAt DESC")
    List<PrivateMessage> findConversations(@Param("userId") Long userId);

    /**
     * 统计未读消息数量
     */
    @Query("SELECT COUNT(m) FROM PrivateMessage m WHERE m.receiverId = :userId AND m.isRead = false")
    long countUnread(@Param("userId") Long userId);

    /**
     * 统计与某用户的未读消息数量
     */
    @Query("SELECT COUNT(m) FROM PrivateMessage m WHERE m.receiverId = :receiverId AND m.senderId = :senderId AND m.isRead = false")
    long countUnreadFrom(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);

    /**
     * 标记消息为已读
     */
    @Query("UPDATE PrivateMessage m SET m.isRead = true WHERE m.receiverId = :receiverId AND m.senderId = :senderId AND m.isRead = false")
    void markAsRead(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);
}
