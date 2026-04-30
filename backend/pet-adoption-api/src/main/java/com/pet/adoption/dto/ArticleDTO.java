package com.pet.adoption.dto;

import com.pet.adoption.entity.Article.ArticleType;
import com.pet.adoption.entity.Article.ArticleStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ArticleDTO {
    private Long id;
    private String title;
    private Long authorId;
    private String authorName;
    private String coverImageUrl;
    private String summary;
    private String content;
    private ArticleType articleType;
    private ArticleStatus status;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}