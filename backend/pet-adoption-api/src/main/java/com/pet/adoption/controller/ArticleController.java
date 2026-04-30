package com.pet.adoption.controller;

import com.pet.adoption.dto.ArticleCreateDTO;
import com.pet.adoption.dto.ArticleDTO;
import com.pet.adoption.service.ArticleService;
import com.pet.adoption.util.Result;
import com.pet.adoption.interceptor.JwtInterceptor;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资讯文章控制器
 * 提供资讯列表、详情等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    /**
     * 获取已发布资讯列表
     *
     * @param page 页码
     * @param size 每页数量
     * @param type 类型筛选
     * @return 资讯列表
     */
    @GetMapping("/articles")
    public Result<Map<String, Object>> getPublishedList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type) {
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ArticleDTO> pageResult;

        if (type != null && !type.isEmpty()) {
            pageResult = articleService.getPublishedListByType(type, pageable);
        } else {
            pageResult = articleService.getPublishedList(pageable);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResult.getContent());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("totalElements", pageResult.getTotalElements());
        result.put("currentPage", page);
        return Result.success(result);
    }

    /**
     * 获取资讯详情
     *
     * @param id 资讯ID
     * @return 资讯详情
     */
    @GetMapping("/articles/{id}")
    public Result<ArticleDTO> getPublishedById(@PathVariable Long id) {
        ArticleDTO result = articleService.getPublishedById(id);
        articleService.incrementViewCount(id);
        return Result.success(result);
    }

    /**
     * 获取热门资讯
     *
     * @param limit 数量限制
     * @return 热门资讯列表
     */
    @GetMapping("/articles/hot")
    public Result<List<ArticleDTO>> getHotArticles(@RequestParam(defaultValue = "5") int limit) {
        List<ArticleDTO> result = articleService.getHotArticles(limit);
        return Result.success(result);
    }

    /**
     * 管理员资讯控制器
     */
    @RestController
    @RequestMapping("/admin/articles")
    @RequiredArgsConstructor
    static class AdminArticleController {

        private final ArticleService articleService;

        /**
         * 获取所有资讯列表（管理员）
         *
         * @param page 页码
         * @param size 每页数量
         * @return 资讯列表
         */
        @GetMapping
        public Result<Map<String, Object>> getAllList(
                @RequestParam(defaultValue = "1") int page,
                @RequestParam(defaultValue = "10") int size) {
            PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<ArticleDTO> pageResult = articleService.getAllList(pageable);

            Map<String, Object> result = new HashMap<>();
            result.put("content", pageResult.getContent());
            result.put("totalPages", pageResult.getTotalPages());
            result.put("totalElements", pageResult.getTotalElements());
            result.put("currentPage", page);
            return Result.success(result);
        }

        /**
         * 获取资讯详情（管理员）
         *
         * @param id 资讯ID
         * @return 资讯详情
         */
        @GetMapping("/{id}")
        public Result<ArticleDTO> getById(@PathVariable Long id) {
            ArticleDTO result = articleService.getById(id);
            return Result.success(result);
        }

        /**
         * 创建资讯
         *
         * @param dto 资讯创建请求
         * @return 创建的资讯
         */
        @PostMapping
        public Result<ArticleDTO> create(@Valid @RequestBody ArticleCreateDTO dto) {
            Long authorId = JwtInterceptor.getCurrentUserId();
            ArticleDTO result = articleService.create(authorId, dto);
            return Result.success(result);
        }

        /**
         * 更新资讯
         *
         * @param id  资讯ID
         * @param dto 更新请求
         * @return 更新后的资讯
         */
        @PutMapping("/{id}")
        public Result<ArticleDTO> update(@PathVariable Long id, @Valid @RequestBody ArticleCreateDTO dto) {
            ArticleDTO result = articleService.update(id, dto);
            return Result.success(result);
        }

        /**
         * 发布资讯
         *
         * @param id 资讯ID
         * @return 更新后的资讯
         */
        @PostMapping("/{id}/publish")
        public Result<ArticleDTO> publish(@PathVariable Long id) {
            ArticleDTO result = articleService.publish(id);
            return Result.success(result);
        }

        /**
         * 取消发布资讯
         *
         * @param id 资讯ID
         * @return 更新后的资讯
         */
        @PostMapping("/{id}/unpublish")
        public Result<ArticleDTO> unpublish(@PathVariable Long id) {
            ArticleDTO result = articleService.unpublish(id);
            return Result.success(result);
        }

        /**
         * 删除资讯
         *
         * @param id 资讯ID
         */
        @DeleteMapping("/{id}")
        public Result<Void> delete(@PathVariable Long id) {
            articleService.delete(id);
            return Result.success(null);
        }
    }
}