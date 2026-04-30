package com.pet.adoption.controller;

import com.pet.adoption.dto.VolunteerRegistrationDTO;
import com.pet.adoption.service.VolunteerService;
import com.pet.adoption.util.Result;
import com.pet.adoption.interceptor.JwtInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 志愿活动报名控制器
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class VolunteerController {

    private final VolunteerService volunteerService;

    /**
     * 报名志愿活动
     */
    @PostMapping("/volunteer/register")
    public Result<VolunteerRegistrationDTO> register(@RequestBody VolunteerRegistrationDTO.RegisterRequest request) {
        Long userId = JwtInterceptor.getCurrentUserId();
        VolunteerRegistrationDTO result = volunteerService.register(userId, request);
        return Result.success(result);
    }

    /**
     * 取消报名
     */
    @PostMapping("/volunteer/cancel/{articleId}")
    public Result<Void> cancel(@PathVariable Long articleId) {
        Long userId = JwtInterceptor.getCurrentUserId();
        volunteerService.cancel(userId, articleId);
        return Result.success(null);
    }

    /**
     * 检查是否已报名
     */
    @GetMapping("/volunteer/check/{articleId}")
    public Result<Map<String, Object>> checkRegistration(@PathVariable Long articleId) {
        Long userId = JwtInterceptor.getCurrentUserId();
        boolean registered = volunteerService.isRegistered(articleId, userId);
        long count = volunteerService.countRegistrations(articleId);

        Map<String, Object> result = new HashMap<>();
        result.put("isRegistered", registered);
        result.put("registrationCount", count);
        return Result.success(result);
    }

    /**
     * 获取我的报名记录
     */
    @GetMapping("/volunteer/my")
    public Result<List<VolunteerRegistrationDTO>> getMyRegistrations() {
        Long userId = JwtInterceptor.getCurrentUserId();
        List<VolunteerRegistrationDTO> result = volunteerService.getMyRegistrations(userId);
        return Result.success(result);
    }

    /**
     * 管理员：获取活动报名列表
     */
    @GetMapping("/admin/volunteer/{articleId}")
    public Result<List<VolunteerRegistrationDTO>> getRegistrations(@PathVariable Long articleId) {
        List<VolunteerRegistrationDTO> result = volunteerService.getRegistrations(articleId);
        return Result.success(result);
    }
}