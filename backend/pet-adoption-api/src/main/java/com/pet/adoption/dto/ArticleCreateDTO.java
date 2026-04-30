package com.pet.adoption.dto;

import com.pet.adoption.entity.Article.ArticleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ArticleCreateDTO {
    @NotBlank(message = "标题不能为空")
    private String title;

    @NotNull(message = "文章类型不能为空")
    private ArticleType articleType;

    private String coverImageUrl;

    private String summary;

    @NotBlank(message = "内容不能为空")
    private String content;
}