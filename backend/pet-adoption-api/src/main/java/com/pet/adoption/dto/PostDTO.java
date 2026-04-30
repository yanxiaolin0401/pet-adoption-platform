package com.pet.adoption.dto;

import com.pet.adoption.entity.Post.ForumCategory;
import com.pet.adoption.entity.Post.PostStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String userAvatar;
    private String title;
    private String summary;
    private String content;
    private ForumCategory forumCategory;
    private PostStatus status;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Boolean isPinned;
    private Boolean isLiked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}