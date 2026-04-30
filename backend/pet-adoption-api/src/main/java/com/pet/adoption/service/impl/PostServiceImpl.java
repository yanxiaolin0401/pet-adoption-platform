package com.pet.adoption.service.impl;

import com.pet.adoption.dto.PostCreateDTO;
import com.pet.adoption.dto.PostDTO;
import com.pet.adoption.entity.Like;
import com.pet.adoption.entity.Like.TargetType;
import com.pet.adoption.entity.Post;
import com.pet.adoption.entity.Post.ForumCategory;
import com.pet.adoption.entity.Post.PostStatus;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.LikeRepository;
import com.pet.adoption.repository.PostRepository;
import com.pet.adoption.service.PostService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final LikeRepository likeRepository;

    @Override
    public PostDTO getById(Long id, Long currentUserId) {
        Post post = postRepository.findByIdWithUser(id)
                .orElseThrow(() -> new BusinessException("帖子不存在"));
        return toDTO(post, currentUserId);
    }

    @Override
    public PostDTO getPublishedById(Long id, Long currentUserId) {
        Post post = postRepository.findByIdWithUser(id)
                .orElseThrow(() -> new BusinessException("帖子不存在"));

        if (post.getStatus() != PostStatus.PUBLISHED) {
            throw new BusinessException("帖子不存在或未发布");
        }

        return toDTO(post, currentUserId);
    }

    @Override
    public Page<PostDTO> getPublishedList(String category, Pageable pageable) {
        if (category != null && !category.isEmpty()) {
            try {
                ForumCategory forumCategory = ForumCategory.valueOf(category.toUpperCase());
                return postRepository.findByStatusAndForumCategory(PostStatus.PUBLISHED, forumCategory, pageable)
                        .map(p -> toDTO(p, null));
            } catch (IllegalArgumentException e) {
                // 忽略无效分类
            }
        }
        return postRepository.findByStatus(PostStatus.PUBLISHED, pageable)
                .map(p -> toDTO(p, null));
    }

    @Override
    public List<PostDTO> getHotPosts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return postRepository.findHotPosts(pageable).stream()
                .filter(p -> p.getStatus() == PostStatus.PUBLISHED)
                .map(p -> toDTO(p, null))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PostDTO create(Long userId, PostCreateDTO dto) {
        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setForumCategory(dto.getForumCategory());
        post.setStatus(PostStatus.PUBLISHED);
        post.setSummary(generateSummary(dto.getContent()));

        Post saved = postRepository.save(post);
        return toDTO(saved, userId);
    }

    @Override
    @Transactional
    public PostDTO update(Long id, Long userId, PostCreateDTO dto) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BusinessException("帖子不存在"));

        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("无权编辑此帖子");
        }

        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setForumCategory(dto.getForumCategory());
        post.setSummary(generateSummary(dto.getContent()));

        Post saved = postRepository.save(post);
        return toDTO(saved, userId);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BusinessException("帖子不存在"));

        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此帖子");
        }

        post.setStatus(PostStatus.DELETED);
        postRepository.save(post);
    }

    @Override
    @Transactional
    public void adminDelete(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BusinessException("帖子不存在"));
        post.setStatus(PostStatus.DELETED);
        postRepository.save(post);
    }

    @Override
    @Transactional
    public boolean toggleLike(Long postId, Long userId) {
        boolean exists = likeRepository.existsByUserIdAndTargetTypeAndTargetId(userId, TargetType.POST, postId);

        if (exists) {
            likeRepository.findByUserIdAndTargetTypeAndTargetId(userId, TargetType.POST, postId)
                    .ifPresent(likeRepository::delete);

            Post post = postRepository.findById(postId).orElse(null);
            if (post != null) {
                post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
                postRepository.save(post);
            }
            return false;
        } else {
            Like like = new Like();
            like.setUserId(userId);
            like.setTargetType(TargetType.POST);
            like.setTargetId(postId);
            likeRepository.save(like);

            Post post = postRepository.findById(postId).orElse(null);
            if (post != null) {
                post.setLikeCount(post.getLikeCount() + 1);
                postRepository.save(post);
            }
            return true;
        }
    }

    @Override
    @Transactional
    public void incrementViewCount(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BusinessException("帖子不存在"));
        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);
    }

    private String generateSummary(String content) {
        if (content == null) return null;
        return content.length() > 100 ? content.substring(0, 100) + "..." : content;
    }

    private PostDTO toDTO(Post post, Long currentUserId) {
        PostDTO dto = new PostDTO();
        dto.setId(post.getId());
        dto.setUserId(post.getUserId());
        dto.setTitle(post.getTitle());
        dto.setSummary(post.getSummary());
        dto.setContent(post.getContent());
        dto.setForumCategory(post.getForumCategory());
        dto.setStatus(post.getStatus());
        dto.setViewCount(post.getViewCount());
        dto.setLikeCount(post.getLikeCount());
        dto.setCommentCount(post.getCommentCount());
        dto.setIsPinned(post.getIsPinned());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());

        if (post.getUser() != null) {
            dto.setUserName(post.getUser().getNickname() != null ?
                    post.getUser().getNickname() : post.getUser().getUsername());
        }

        if (currentUserId != null) {
            dto.setIsLiked(likeRepository.existsByUserIdAndTargetTypeAndTargetId(
                    currentUserId, TargetType.POST, post.getId()));
        }

        return dto;
    }
}