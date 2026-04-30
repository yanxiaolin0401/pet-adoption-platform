package com.pet.adoption.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 数据备份记录实体
 *
 * @author sunhui
 * @since 1.0.0
 */
@Entity
@Table(name = "database_backups")
@Data
public class DatabaseBackup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 备份文件名
     */
    @Column(name = "file_name", nullable = false, length = 200)
    private String fileName;

    /**
     * 文件路径
     */
    @Column(name = "file_path", length = 500)
    private String filePath;

    /**
     * 文件大小（字节）
     */
    @Column(name = "file_size")
    private Long fileSize;

    /**
     * 操作用户ID
     */
    @Column(name = "operator_id")
    private Long operatorId;

    /**
     * 操作用户名
     */
    @Column(name = "operator_name", length = 50)
    private String operatorName;

    /**
     * 备份状态（SUCCESS/FAIL）
     */
    @Column(name = "status", length = 10)
    private String status = "SUCCESS";

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}