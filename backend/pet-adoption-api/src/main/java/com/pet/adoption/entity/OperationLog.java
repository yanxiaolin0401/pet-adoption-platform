package com.pet.adoption.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 操作日志实体
 *
 * @author sunhui
 * @since 1.0.0
 */
@Entity
@Table(name = "operation_logs")
@Data
public class OperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 操作用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 操作用户名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 操作类型（CREATE/UPDATE/DELETE/LOGIN/EXPORT等）
     */
    @Column(name = "action", length = 20)
    private String action;

    /**
     * 操作模块（PET/USER/ADOPTION/ARTICLE等）
     */
    @Column(name = "module", length = 30)
    private String module;

    /**
     * 操作描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 请求URL
     */
    @Column(name = "request_url", length = 500)
    private String requestUrl;

    /**
     * 请求方法（GET/POST/PUT/DELETE）
     */
    @Column(name = "request_method", length = 10)
    private String requestMethod;

    /**
     * 请求参数
     */
    @Column(name = "request_params", columnDefinition = "TEXT")
    private String requestParams;

    /**
     * IP地址
     */
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    /**
     * 操作状态（SUCCESS/FAIL）
     */
    @Column(name = "status", length = 10)
    private String status = "SUCCESS";

    /**
     * 错误信息
     */
    @Column(name = "error_msg", columnDefinition = "TEXT")
    private String errorMsg;

    /**
     * 操作时间
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
