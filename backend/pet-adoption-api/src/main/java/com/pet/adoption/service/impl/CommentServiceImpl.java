package com.pet.adoption.service.impl;

import com.pet.adoption.dto.CommentCreateDTO;
import com.pet.adoption.dto.CommentDTO;
import com.pet.adoption.entity.Comment;
import com.pet.adoption.entity.Like;
import com.pet.adoption.entity.Like.TargetType;
import com.pet.adoption.entity.Post;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.CommentRepository;
import com.pet.adoption.repository.LikeRepository;
import com.pet.adoption.repository.PostRepository;
import com.pet.adoption.service.CommentService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final LikeRepository likeRepository;

    @Override
    public List<CommentDTO> getByPostId(Long postId, Long currentUserId) {
        return commentRepository.findByPostIdWithUser(postId).stream()
                .map(c -> toDTO(c, currentUserId))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommentDTO create(Long userId, CommentCreateDTO dto) {
        Post post = postRepository.findById(dto.getPostId())
                .orElseThrow(() -> new BusinessException("帖子不存在"));

        Comment comment = new Comment();
        comment.setPostId(dto.getPostId());
        comment.setUserId(userId);
        comment.setParentId(dto.getParentId());
        comment.setContent(dto.getContent());

        Comment saved = commentRepository.save(comment);

        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);

        return toDTO(saved, userId);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("评论不存在"));

        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此评论");
        }

        Post post = postRepository.findById(comment.getPostId()).orElse(null);
        if (post != null) {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            postRepository.save(post);
        }

        commentRepository.delete(comment);
    }

    @Override
    @Transactional
    public boolean toggleLike(Long commentId, Long userId) {
        boolean exists = likeRepository.existsByUserIdAndTargetTypeAndTargetId(userId, TargetType.COMMENT, commentId);

        if (exists) {
            likeRepository.findByUserIdAndTargetTypeAndTargetId(userId, TargetType.COMMENT, commentId)
                    .ifPresent(likeRepository::delete);

            Comment comment = commentRepository.findById(commentId).orElse(null);
            if (comment != null) {
                comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
                commentRepository.save(comment);
            }
            return false;
        } else {
            Like like = new Like();
            like.setUserId(userId);
            like.setTargetType(TargetType.COMMENT);
            like.setTargetId(commentId);
            likeRepository.save(like);

            Comment comment = commentRepository.findById(commentId).orElse(null);
            if (comment != null) {
                comment.setLikeCount(comment.getLikeCount() + 1);
                commentRepository.save(comment);
            }
            return true;
        }
    }

    private CommentDTO toDTO(Comment comment, Long currentUserId) {
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setPostId(comment.getPostId());
        dto.setUserId(comment.getUserId());
        dto.setParentId(comment.getParentId());
        dto.setContent(comment.getContent());
        dto.setLikeCount(comment.getLikeCount());
        dto.setCreatedAt(comment.getCreatedAt());

        if (comment.getUser() != null) {
            dto.setUserName(comment.getUser().getNickname() != null ?
                    comment.getUser().getNickname() : comment.getUser().getUsername());
        }

        if (currentUserId != null) {
            dto.setIsLiked(likeRepository.existsByUserIdAndTargetTypeAndTargetId(
                    currentUserId, TargetType.COMMENT, comment.getId()));
        }

        return dto;
    }
}