package com.pet.adoption.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 志愿活动报名实体
 */
@Data
@Entity
@Table(name = "volunteer_registrations",
       uniqueConstraints = @UniqueConstraint(columnNames = {"article_id", "user_id"}))
public class VolunteerRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的资讯文章ID（志愿活动类型）
     */
    @Column(name = "article_id", nullable = false)
    private Long articleId;

    /**
     * 报名用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 报名用户（懒加载）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    /**
     * 联系电话
     */
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    /**
     * 备注
     */
    @Column(columnDefinition = "TEXT")
    private String remark;

    /**
     * 状态（PENDING-待确认, CONFIRMED-已确认, CANCELLED-已取消）
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RegistrationStatus status = RegistrationStatus.PENDING;

    /**
     * 报名时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum RegistrationStatus {
        PENDING, CONFIRMED, CANCELLED
    }
}
