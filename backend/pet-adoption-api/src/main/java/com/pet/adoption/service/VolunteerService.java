package com.pet.adoption.service;

import com.pet.adoption.dto.VolunteerRegistrationDTO;
import java.util.List;

/**
 * 志愿活动报名服务接口
 */
public interface VolunteerService {

    /**
     * 报名志愿活动
     */
    VolunteerRegistrationDTO register(Long userId, VolunteerRegistrationDTO.RegisterRequest request);

    /**
     * 取消报名
     */
    void cancel(Long userId, Long articleId);

    /**
     * 检查是否已报名
     */
    boolean isRegistered(Long articleId, Long userId);

    /**
     * 获取用户的报名记录
     */
    List<VolunteerRegistrationDTO> getMyRegistrations(Long userId);

    /**
     * 获取某活动的报名列表（管理员）
     */
    List<VolunteerRegistrationDTO> getRegistrations(Long articleId);

    /**
     * 获取报名统计
     */
    long countRegistrations(Long articleId);
}