package com.pet.adoption.controller;

import com.pet.adoption.dto.CommentCreateDTO;
import com.pet.adoption.dto.CommentDTO;
import com.pet.adoption.dto.PostCreateDTO;
import com.pet.adoption.dto.PostDTO;
import com.pet.adoption.service.CommentService;
import com.pet.adoption.service.PostService;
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
 * 论坛帖子控制器
 * 提供帖子列表、详情、评论、点赞等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final CommentService commentService;

    /**
     * 获取已发布帖子列表
     *
     * @param page     页码
     * @param size     每页数量
     * @param category 分类筛选
     * @return 帖子列表
     */
    @GetMapping("/posts")
    public Result<Map<String, Object>> getPublishedList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category) {
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<PostDTO> pageResult = postService.getPublishedList(category, pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResult.getContent());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("totalElements", pageResult.getTotalElements());
        result.put("currentPage", page);
        return Result.success(result);
    }

    /**
     * 获取热门帖子
     *
     * @param limit 数量限制
     * @return 热门帖子列表
     */
    @GetMapping("/posts/hot")
    public Result<List<PostDTO>> getHotPosts(@RequestParam(defaultValue = "5") int limit) {
        List<PostDTO> result = postService.getHotPosts(limit);
        return Result.success(result);
    }

    /**
     * 获取帖子详情
     *
     * @param id 帖子ID
     * @return 帖子详情
     */
    @GetMapping("/posts/{id}")
    public Result<PostDTO> getPublishedById(@PathVariable Long id) {
        Long currentUserId = null;
        try {
            currentUserId = JwtInterceptor.getCurrentUserId();
        } catch (Exception e) {
            // 未登录用户
        }

        PostDTO result = postService.getPublishedById(id, currentUserId);
        postService.incrementViewCount(id);
        return Result.success(result);
    }

    /**
     * 创建帖子
     *
     * @param dto 帖子创建请求
     * @return 创建的帖子
     */
    @PostMapping("/posts")
    public Result<PostDTO> create(@Valid @RequestBody PostCreateDTO dto) {
        Long userId = JwtInterceptor.getCurrentUserId();
        PostDTO result = postService.create(userId, dto);
        return Result.success(result);
    }

    /**
     * 更新帖子
     *
     * @param id  帖子ID
     * @param dto 更新请求
     * @return 更新后的帖子
     */
    @PutMapping("/posts/{id}")
    public Result<PostDTO> update(@PathVariable Long id, @Valid @RequestBody PostCreateDTO dto) {
        Long userId = JwtInterceptor.getCurrentUserId();
        PostDTO result = postService.update(id, userId, dto);
        return Result.success(result);
    }

    /**
     * 删除帖子
     *
     * @param id 帖子ID
     */
    @DeleteMapping("/posts/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = JwtInterceptor.getCurrentUserId();
        postService.delete(id, userId);
        return Result.success(null);
    }

    /**
     * 点赞/取消点赞帖子
     *
     * @param id 帖子ID
     * @return 点赞状态
     */
    @PostMapping("/posts/{id}/like")
    public Result<Map<String, Object>> toggleLike(@PathVariable Long id) {
        Long userId = JwtInterceptor.getCurrentUserId();
        boolean liked = postService.toggleLike(id, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("liked", liked);
        result.put("message", liked ? "点赞成功" : "取消点赞");
        return Result.success(result);
    }

    /**
     * 获取帖子评论列表
     *
     * @param id 帖子ID
     * @return 评论列表
     */
    @GetMapping("/posts/{id}/comments")
    public Result<List<CommentDTO>> getComments(@PathVariable Long id) {
        Long currentUserId = null;
        try {
            currentUserId = JwtInterceptor.getCurrentUserId();
        } catch (Exception e) {
            // 未登录用户
        }

        List<CommentDTO> result = commentService.getByPostId(id, currentUserId);
        return Result.success(result);
    }

    /**
     * 发表评论
     *
     * @param id  帖子ID
     * @param dto 评论内容
     * @return 创建的评论
     */
    @PostMapping("/posts/{id}/comments")
    public Result<CommentDTO> createComment(@PathVariable Long id, @Valid @RequestBody CommentCreateDTO dto) {
        Long userId = JwtInterceptor.getCurrentUserId();
        dto.setPostId(id);
        CommentDTO result = commentService.create(userId, dto);
        return Result.success(result);
    }

    /**
     * 点赞/取消点赞评论
     *
     * @param id 评论ID
     * @return 点赞状态
     */
    @PostMapping("/comments/{id}/like")
    public Result<Map<String, Object>> toggleCommentLike(@PathVariable Long id) {
        Long userId = JwtInterceptor.getCurrentUserId();
        boolean liked = commentService.toggleLike(id, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("liked", liked);
        return Result.success(result);
    }

    /**
     * 删除评论
     *
     * @param id 评论ID
     */
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        Long userId = JwtInterceptor.getCurrentUserId();
        commentService.delete(id, userId);
        return Result.success(null);
    }

    /**
     * 管理员帖子控制器
     */
    @RestController
    @RequestMapping("/admin/posts")
    @RequiredArgsConstructor
    static class AdminPostController {

        private final PostService postService;

        /**
         * 删除帖子（管理员）
         *
         * @param id 帖子ID
         */
        @DeleteMapping("/{id}")
        public Result<Void> delete(@PathVariable Long id) {
            postService.adminDelete(id);
            return Result.success(null);
        }
    }
}