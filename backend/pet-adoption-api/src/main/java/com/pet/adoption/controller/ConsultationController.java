package com.pet.adoption.controller;

import com.pet.adoption.dto.ConsultationCreateDTO;
import com.pet.adoption.dto.ConsultationDTO;
import com.pet.adoption.dto.ReplyDTO;
import com.pet.adoption.service.ConsultationService;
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
 * 咨询控制器
 * 提供咨询提交、查询、回复等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService consultationService;

    /**
     * 提交咨询
     *
     * @param dto 咨询内容
     * @return 创建的咨询
     */
    @PostMapping("/consultations")
    public Result<ConsultationDTO> create(@Valid @RequestBody ConsultationCreateDTO dto) {
        Long userId = JwtInterceptor.getCurrentUserId();
        ConsultationDTO result = consultationService.create(userId, dto);
        return Result.success(result);
    }

    /**
     * 获取我的咨询列表
     *
     * @return 咨询列表
     */
    @GetMapping("/consultations")
    public Result<List<ConsultationDTO>> getMyList() {
        Long userId = JwtInterceptor.getCurrentUserId();
        List<ConsultationDTO> result = consultationService.getByUserId(userId);
        return Result.success(result);
    }

    /**
     * 获取咨询详情
     *
     * @param id 咨询ID
     * @return 咨询详情
     */
    @GetMapping("/consultations/{id}")
    public Result<ConsultationDTO> getById(@PathVariable Long id) {
        ConsultationDTO result = consultationService.getById(id);
        return Result.success(result);
    }

    /**
     * 管理员咨询控制器
     */
    @RestController
    @RequestMapping("/admin/consultations")
    @RequiredArgsConstructor
    static class AdminConsultationController {

        private final ConsultationService consultationService;

        /**
         * 获取所有咨询列表（管理员）
         *
         * @param page   页码
         * @param size   每页数量
         * @param status 状态筛选
         * @return 咨询列表
         */
        @GetMapping
        public Result<Map<String, Object>> getAllList(
                @RequestParam(defaultValue = "1") int page,
                @RequestParam(defaultValue = "10") int size,
                @RequestParam(required = false) String status) {
            PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<ConsultationDTO> pageResult;

            if ("PENDING".equals(status)) {
                pageResult = consultationService.getPendingList(pageable);
            } else {
                pageResult = consultationService.getAllList(pageable);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("content", pageResult.getContent());
            result.put("totalPages", pageResult.getTotalPages());
            result.put("totalElements", pageResult.getTotalElements());
            result.put("currentPage", page);
            return Result.success(result);
        }

        /**
         * 获取咨询详情（管理员）
         *
         * @param id 咨询ID
         * @return 咨询详情
         */
        @GetMapping("/{id}")
        public Result<ConsultationDTO> getById(@PathVariable Long id) {
            ConsultationDTO result = consultationService.getById(id);
            return Result.success(result);
        }

        /**
         * 回复咨询
         *
         * @param id  咨询ID
         * @param dto 回复内容
         * @return 更新后的咨询
         */
        @PostMapping("/{id}/reply")
        public Result<ConsultationDTO> reply(@PathVariable Long id, @Valid @RequestBody ReplyDTO dto) {
            Long handlerId = JwtInterceptor.getCurrentUserId();
            ConsultationDTO result = consultationService.reply(id, handlerId, dto);
            return Result.success(result);
        }

        /**
         * 关闭咨询
         *
         * @param id 咨询ID
         */
        @PostMapping("/{id}/close")
        public Result<Void> close(@PathVariable Long id) {
            consultationService.close(id);
            return Result.success(null);
        }
    }
}