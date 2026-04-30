package com.pet.adoption.service;

import com.pet.adoption.dto.OperationLogDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OperationLogService {

    /**
     * 记录操作日志
     */
    void log(Long userId, String userName, String action, String module,
             String description, String requestUrl, String requestMethod,
             String requestParams, String ipAddress, String status, String errorMsg);

    /**
     * 获取日志列表
     */
    Page<OperationLogDTO> getLogs(String module, String action, Long userId, Pageable pageable);

    /**
     * 获取所有模块
     */
    List<String> getAllModules();

    /**
     * 获取所有操作类型
     */
    List<String> getAllActions();

    /**
     * 清空日志
     */
    void clearAll();
}