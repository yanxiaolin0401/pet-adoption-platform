package com.pet.adoption.controller;

import com.pet.adoption.dto.OperationLogDTO;
import com.pet.adoption.dto.DatabaseBackupDTO;
import com.pet.adoption.interceptor.JwtInterceptor;
import com.pet.adoption.service.OperationLogService;
import com.pet.adoption.service.DatabaseBackupService;
import com.pet.adoption.util.Result;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/system")
@RequiredArgsConstructor
public class SystemController {

    private final OperationLogService operationLogService;
    private final DatabaseBackupService databaseBackupService;

    // ==================== 操作日志 ====================

    @GetMapping("/logs")
    public Result<Map<String, Object>> getLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long userId) {
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OperationLogDTO> pageResult = operationLogService.getLogs(module, action, userId, pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResult.getContent());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("totalElements", pageResult.getTotalElements());
        result.put("currentPage", page);
        return Result.success(result);
    }

    @GetMapping("/logs/modules")
    public Result<List<String>> getAllModules() {
        return Result.success(operationLogService.getAllModules());
    }

    @GetMapping("/logs/actions")
    public Result<List<String>> getAllActions() {
        return Result.success(operationLogService.getAllActions());
    }

    @DeleteMapping("/logs")
    public Result<Void> clearLogs() {
        operationLogService.clearAll();
        return Result.success(null);
    }

    // ==================== 数据库备份 ====================

    @PostMapping("/backups")
    public Result<DatabaseBackupDTO> createBackup() {
        Long operatorId = JwtInterceptor.getCurrentUserId();
        String operatorName = "admin"; // 可以从用户服务获取
        DatabaseBackupDTO result = databaseBackupService.createBackup(operatorId, operatorName);
        return Result.success(result);
    }

    @GetMapping("/backups")
    public Result<Map<String, Object>> getBackups(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<DatabaseBackupDTO> pageResult = databaseBackupService.getBackups(pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResult.getContent());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("totalElements", pageResult.getTotalElements());
        result.put("currentPage", page);
        return Result.success(result);
    }

    @GetMapping("/backups/{id}/download")
    public void downloadBackup(@PathVariable Long id, HttpServletResponse response) {
        try {
            Long operatorId = JwtInterceptor.getCurrentUserId();
            DatabaseBackupDTO backup = databaseBackupService.getBackups(
                    PageRequest.of(0, 1000)).getContent().stream()
                    .filter(b -> b.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("备份不存在"));

            InputStream is = databaseBackupService.getBackupFile(id, operatorId);

            response.setContentType("application/sql");
            response.setHeader("Content-Disposition",
                    "attachment; filename=" + URLEncoder.encode(backup.getFileName(), StandardCharsets.UTF_8));

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                response.getOutputStream().write(buffer, 0, bytesRead);
            }
            is.close();
        } catch (Exception e) {
            throw new RuntimeException("下载失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/backups/{id}")
    public Result<Void> deleteBackup(@PathVariable Long id) {
        databaseBackupService.deleteBackup(id);
        return Result.success(null);
    }
}