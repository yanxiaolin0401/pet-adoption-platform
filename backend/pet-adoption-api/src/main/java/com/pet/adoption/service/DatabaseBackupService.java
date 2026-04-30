package com.pet.adoption.service;

import com.pet.adoption.dto.DatabaseBackupDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.InputStream;

public interface DatabaseBackupService {

    /**
     * 创建备份
     */
    DatabaseBackupDTO createBackup(Long operatorId, String operatorName);

    /**
     * 获取备份列表
     */
    Page<DatabaseBackupDTO> getBackups(Pageable pageable);

    /**
     * 获取备份文件
     */
    InputStream getBackupFile(Long id, Long operatorId);

    /**
     * 删除备份
     */
    void deleteBackup(Long id);
}