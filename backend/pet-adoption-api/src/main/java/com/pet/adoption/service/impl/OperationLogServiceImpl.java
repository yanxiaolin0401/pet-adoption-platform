package com.pet.adoption.service.impl;

import com.pet.adoption.dto.OperationLogDTO;
import com.pet.adoption.entity.OperationLog;
import com.pet.adoption.repository.OperationLogRepository;
import com.pet.adoption.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogRepository operationLogRepository;

    @Override
    @Async
    @Transactional
    public void log(Long userId, String userName, String action, String module,
                    String description, String requestUrl, String requestMethod,
                    String requestParams, String ipAddress, String status, String errorMsg) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUserName(userName);
        log.setAction(action);
        log.setModule(module);
        log.setDescription(description);
        log.setRequestUrl(requestUrl);
        log.setRequestMethod(requestMethod);
        log.setRequestParams(requestParams);
        log.setIpAddress(ipAddress);
        log.setStatus(status);
        log.setErrorMsg(errorMsg);
        operationLogRepository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OperationLogDTO> getLogs(String module, String action, Long userId, Pageable pageable) {
        return operationLogRepository.findAllWithFilters(module, action, userId, pageable)
                .map(this::toDTO);
    }

    @Override
    public List<String> getAllModules() {
        return operationLogRepository.findAllModules();
    }

    @Override
    public List<String> getAllActions() {
        return operationLogRepository.findAllActions();
    }

    @Override
    @Transactional
    public void clearAll() {
        operationLogRepository.deleteAll();
    }

    private OperationLogDTO toDTO(OperationLog log) {
        OperationLogDTO dto = new OperationLogDTO();
        dto.setId(log.getId());
        dto.setUserId(log.getUserId());
        dto.setUserName(log.getUserName());
        dto.setAction(log.getAction());
        dto.setModule(log.getModule());
        dto.setDescription(log.getDescription());
        dto.setRequestUrl(log.getRequestUrl());
        dto.setRequestMethod(log.getRequestMethod());
        dto.setIpAddress(log.getIpAddress());
        dto.setStatus(log.getStatus());
        dto.setErrorMsg(log.getErrorMsg());
        dto.setCreatedAt(log.getCreatedAt());
        return dto;
    }
}