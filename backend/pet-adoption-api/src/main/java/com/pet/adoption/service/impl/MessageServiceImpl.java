package com.pet.adoption.service.impl;

import com.pet.adoption.dto.MessageDTO;
import com.pet.adoption.entity.PrivateMessage;
import com.pet.adoption.entity.User;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.PrivateMessageRepository;
import com.pet.adoption.repository.UserRepository;
import com.pet.adoption.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final PrivateMessageRepository messageRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public MessageDTO sendMessage(Long senderId, Long receiverId, String content) {
        if (senderId.equals(receiverId)) {
            throw BusinessException.badRequest("不能给自己发送私信");
        }

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> BusinessException.notFound("接收用户不存在"));

        PrivateMessage message = new PrivateMessage();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setIsRead(false);

        PrivateMessage saved = messageRepository.save(message);
        return toDTO(saved);
    }

    @Override
    public List<MessageDTO> getConversation(Long userId, Long otherUserId) {
        return messageRepository.findConversation(userId, otherUserId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageDTO.ConversationDTO> getConversations(Long userId) {
        List<PrivateMessage> messages = messageRepository.findConversations(userId);
        List<MessageDTO.ConversationDTO> conversations = new ArrayList<>();

        for (PrivateMessage msg : messages) {
            MessageDTO.ConversationDTO conv = new MessageDTO.ConversationDTO();

            // 确定对方用户
            User otherUser = msg.getSenderId().equals(userId) ? msg.getReceiver() : msg.getSender();
            conv.setUserId(otherUser.getId());
            conv.setUserName(otherUser.getNickname() != null ? otherUser.getNickname() : otherUser.getUsername());
            conv.setUserAvatar(otherUser.getAvatarUrl());
            conv.setLastMessage(msg.getContent());
            conv.setLastTime(msg.getCreatedAt());

            // 计算未读数
            long unread = msg.getSenderId().equals(userId) ? 0 :
                    messageRepository.countUnreadFrom(userId, otherUser.getId());
            conv.setUnreadCount(unread);

            conversations.add(conv);
        }

        return conversations;
    }

    @Override
    public long getUnreadCount(Long userId) {
        return messageRepository.countUnread(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long userId, Long otherUserId) {
        List<PrivateMessage> unreadMessages = messageRepository.findConversation(userId, otherUserId)
                .stream()
                .filter(m -> m.getReceiverId().equals(userId) && !m.getIsRead())
                .collect(Collectors.toList());

        for (PrivateMessage msg : unreadMessages) {
            msg.setIsRead(true);
            messageRepository.save(msg);
        }
    }

    private MessageDTO toDTO(PrivateMessage message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setSenderId(message.getSenderId());
        dto.setReceiverId(message.getReceiverId());
        dto.setContent(message.getContent());
        dto.setIsRead(message.getIsRead());
        dto.setCreatedAt(message.getCreatedAt());

        if (message.getSender() != null) {
            dto.setSenderName(message.getSender().getNickname() != null ?
                    message.getSender().getNickname() : message.getSender().getUsername());
            dto.setSenderAvatar(message.getSender().getAvatarUrl());
        }

        if (message.getReceiver() != null) {
            dto.setReceiverName(message.getReceiver().getNickname() != null ?
                    message.getReceiver().getNickname() : message.getReceiver().getUsername());
        }

        return dto;
    }
}