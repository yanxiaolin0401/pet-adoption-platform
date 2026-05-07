package com.pet.adoption.controller;

import com.pet.adoption.dto.AdoptionApplyDTO;
import com.pet.adoption.dto.AdoptionCancelDTO;
import com.pet.adoption.dto.AdoptionDTO;
import com.pet.adoption.dto.AdoptionReviewDTO;
import com.pet.adoption.entity.AdoptionApplication.ApplicationStatus;
import com.pet.adoption.service.AdoptionService;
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
 * 领养申请控制器
 * 提供领养申请提交、查询、取消等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdoptionController {

    private final AdoptionService adoptionService;

    /**
     * 提交领养申请
     *
     * @param dto 申请信息
     * @return 申请详情
     */
    @PostMapping("/adoptions")
    public Result<AdoptionDTO> apply(@Valid @RequestBody AdoptionApplyDTO dto) {
        Long userId = JwtInterceptor.getCurrentUserId();
        AdoptionDTO result = adoptionService.apply(userId, dto);
        return Result.success(result);
    }

    /**
     * 获取申请详情
     *
     * @param id 申请ID
     * @return 申请详情
     */
    @GetMapping("/adoptions/{id}")
    public Result<AdoptionDTO> getById(@PathVariable Long id) {
        AdoptionDTO result = adoptionService.getById(id);
        return Result.success(result);
    }

    /**
     * 获取我的申请列表（分页）
     *
     * @param page 页码
     * @param size 每页数量
     * @return 申请列表
     */
    @GetMapping("/adoptions")
    public Result<Map<String, Object>> getMyApplications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = JwtInterceptor.getCurrentUserId();
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<AdoptionDTO> pageResult = adoptionService.getMyApplications(userId, pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResult.getContent());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("totalElements", pageResult.getTotalElements());
        result.put("currentPage", page);
        return Result.success(result);
    }

    /**
     * 获取我的申请列表（不分页）
     *
     * @return 申请列表
     */
    @GetMapping("/adoptions/list")
    public Result<List<AdoptionDTO>> getMyApplicationsList() {
        Long userId = JwtInterceptor.getCurrentUserId();
        List<AdoptionDTO> result = adoptionService.getMyApplicationsWithPet(userId);
        return Result.success(result);
    }

    /**
     * 检查是否已申请某宠物
     *
     * @param petId 宠物ID
     * @return 申请状态
     */
    @GetMapping("/adoptions/check")
    public Result<Map<String, Object>> checkApplication(@RequestParam Long petId) {
        Long userId = JwtInterceptor.getCurrentUserId();
        boolean hasApplied = adoptionService.hasApplied(petId, userId);
        boolean hasPendingOrApproved = adoptionService.hasPendingOrApproved(petId, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("hasApplied", hasApplied);
        result.put("hasPendingOrApproved", hasPendingOrApproved);
        return Result.success(result);
    }

    /**
     * 获取我的申请统计数据
     *
     * @return 各状态申请数量
     */
    @GetMapping("/adoptions/stats")
    public Result<Map<String, Object>> getStats() {
        Long userId = JwtInterceptor.getCurrentUserId();
        Map<String, Object> stats = new HashMap<>();
        stats.put("pending", adoptionService.countByApplicantAndStatus(userId, ApplicationStatus.PENDING));
        stats.put("approved", adoptionService.countByApplicantAndStatus(userId, ApplicationStatus.APPROVED));
        stats.put("rejected", adoptionService.countByApplicantAndStatus(userId, ApplicationStatus.REJECTED));
        stats.put("cancelled", adoptionService.countByApplicantAndStatus(userId, ApplicationStatus.CANCELLED));
        return Result.success(stats);
    }

    /**
     * 取消申请
     *
     * @param id  申请ID
     * @param dto 取消原因
     * @return 更新后的申请详情
     */
    @PostMapping("/adoptions/{id}/cancel")
    public Result<AdoptionDTO> cancel(@PathVariable Long id, @RequestBody(required = false) AdoptionCancelDTO dto) {
        Long userId = JwtInterceptor.getCurrentUserId();
        String reason = dto == null ? null : dto.getCancelReason();
        AdoptionDTO result = adoptionService.cancel(id, userId, reason);
        return Result.success(result);
    }

    /**
     * 获取领养协议
     *
     * @param id 申请ID
     * @return 协议内容
     */
    @GetMapping("/adoptions/{id}/agreement")
    public Result<Map<String, String>> getAgreement(@PathVariable Long id) {
        Long userId = JwtInterceptor.getCurrentUserId();
        String agreementContent = adoptionService.getAgreement(id, userId);
        Map<String, String> result = new HashMap<>();
        result.put("agreementContent", agreementContent);
        return Result.success(result);
    }

    /**
     * 管理员领养审批控制器
     */
    @RestController
    @RequestMapping("/admin/adoptions")
    @RequiredArgsConstructor
    static class AdminAdoptionController {

        private final AdoptionService adoptionService;

        /**
         * 获取所有申请列表（管理员）
         *
         * @param page   页码
         * @param size   每页数量
         * @param status 状态筛选
         * @return 申请列表
         */
        @GetMapping
        public Result<Map<String, Object>> getAllApplications(
                @RequestParam(defaultValue = "1") int page,
                @RequestParam(defaultValue = "10") int size,
                @RequestParam(required = false) String status) {
            PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<AdoptionDTO> pageResult;

            if (status != null && !status.isEmpty()) {
                try {
                    ApplicationStatus appStatus = ApplicationStatus.valueOf(status);
                    pageResult = adoptionService.getApplicationsByStatus(appStatus, pageable);
                } catch (IllegalArgumentException e) {
                    // 无效状态，返回全部
                    pageResult = adoptionService.getAllApplications(pageable);
                }
            } else {
                pageResult = adoptionService.getAllApplications(pageable);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("content", pageResult.getContent());
            result.put("totalPages", pageResult.getTotalPages());
            result.put("totalElements", pageResult.getTotalElements());
            result.put("currentPage", page);
            return Result.success(result);
        }

        /**
         * 获取申请详情（管理员）
         *
         * @param id 申请ID
         * @return 申请详情
         */
        @GetMapping("/{id}")
        public Result<AdoptionDTO> getById(@PathVariable Long id) {
            AdoptionDTO result = adoptionService.getById(id);
            return Result.success(result);
        }

        /**
         * 审批通过
         *
         * @param id  申请ID
         * @param dto 审批备注
         * @return 更新后的申请详情
         */
        @PostMapping("/{id}/approve")
        public Result<AdoptionDTO> approve(@PathVariable Long id, @Valid @RequestBody AdoptionReviewDTO dto) {
            Long reviewerId = JwtInterceptor.getCurrentUserId();
            AdoptionDTO result = adoptionService.approve(id, reviewerId, dto);
            return Result.success(result);
        }

        /**
         * 审批拒绝
         *
         * @param id  申请ID
         * @param dto 拒绝原因
         * @return 更新后的申请详情
         */
        @PostMapping("/{id}/reject")
        public Result<AdoptionDTO> reject(@PathVariable Long id, @Valid @RequestBody AdoptionReviewDTO dto) {
            Long reviewerId = JwtInterceptor.getCurrentUserId();
            AdoptionDTO result = adoptionService.reject(id, reviewerId, dto);
            return Result.success(result);
        }

        /**
         * 获取申请统计数据（管理员）
         *
         * @return 各状态申请数量
         */
        @GetMapping("/stats")
        public Result<Map<String, Object>> getStats() {
            Map<String, Object> stats = new HashMap<>();
            stats.put("pending", adoptionService.countPending());
            stats.put("approved", adoptionService.countApproved());
            stats.put("rejected", adoptionService.countRejected());
            stats.put("cancelled", adoptionService.countCancelled());
            return Result.success(stats);
        }
    }
}
