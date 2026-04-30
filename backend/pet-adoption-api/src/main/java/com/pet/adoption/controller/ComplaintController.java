package com.pet.adoption.controller;

import com.pet.adoption.dto.ComplaintCreateDTO;
import com.pet.adoption.dto.ComplaintDTO;
import com.pet.adoption.dto.ReplyDTO;
import com.pet.adoption.service.ComplaintService;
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
 * 投诉控制器
 * 提供投诉提交、查询、回复等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    /**
     * 提交投诉
     *
     * @param dto 投诉内容
     * @return 创建的投诉
     */
    @PostMapping("/complaints")
    public Result<ComplaintDTO> create(@Valid @RequestBody ComplaintCreateDTO dto) {
        Long userId = JwtInterceptor.getCurrentUserId();
        ComplaintDTO result = complaintService.create(userId, dto);
        return Result.success(result);
    }

    /**
     * 获取我的投诉列表
     *
     * @return 投诉列表
     */
    @GetMapping("/complaints")
    public Result<List<ComplaintDTO>> getMyList() {
        Long userId = JwtInterceptor.getCurrentUserId();
        List<ComplaintDTO> result = complaintService.getByUserId(userId);
        return Result.success(result);
    }

    /**
     * 获取投诉详情
     *
     * @param id 投诉ID
     * @return 投诉详情
     */
    @GetMapping("/complaints/{id}")
    public Result<ComplaintDTO> getById(@PathVariable Long id) {
        ComplaintDTO result = complaintService.getById(id);
        return Result.success(result);
    }

    /**
     * 管理员投诉控制器
     */
    @RestController
    @RequestMapping("/admin/complaints")
    @RequiredArgsConstructor
    static class AdminComplaintController {

        private final ComplaintService complaintService;

        /**
         * 获取所有投诉列表（管理员）
         *
         * @param page   页码
         * @param size   每页数量
         * @param status 状态筛选
         * @return 投诉列表
         */
        @GetMapping
        public Result<Map<String, Object>> getAllList(
                @RequestParam(defaultValue = "1") int page,
                @RequestParam(defaultValue = "10") int size,
                @RequestParam(required = false) String status) {
            PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<ComplaintDTO> pageResult;

            if ("PENDING".equals(status)) {
                pageResult = complaintService.getPendingList(pageable);
            } else {
                pageResult = complaintService.getAllList(pageable);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("content", pageResult.getContent());
            result.put("totalPages", pageResult.getTotalPages());
            result.put("totalElements", pageResult.getTotalElements());
            result.put("currentPage", page);
            return Result.success(result);
        }

        /**
         * 获取投诉详情（管理员）
         *
         * @param id 投诉ID
         * @return 投诉详情
         */
        @GetMapping("/{id}")
        public Result<ComplaintDTO> getById(@PathVariable Long id) {
            ComplaintDTO result = complaintService.getById(id);
            return Result.success(result);
        }

        /**
         * 回复投诉
         *
         * @param id  投诉ID
         * @param dto 回复内容
         * @return 更新后的投诉
         */
        @PostMapping("/{id}/reply")
        public Result<ComplaintDTO> reply(@PathVariable Long id, @Valid @RequestBody ReplyDTO dto) {
            Long handlerId = JwtInterceptor.getCurrentUserId();
            ComplaintDTO result = complaintService.reply(id, handlerId, dto);
            return Result.success(result);
        }

        /**
         * 关闭投诉
         *
         * @param id 投诉ID
         */
        @PostMapping("/{id}/close")
        public Result<Void> close(@PathVariable Long id) {
            complaintService.close(id);
            return Result.success(null);
        }
    }
}