package com.pet.adoption.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 领养申请实体类
 * 记录用户提交的领养申请信息
 *
 * @author sunhui
 * @since 1.0.0
 */
@Data
@Entity
@Table(name = "adoption_applications")
public class AdoptionApplication {

    /**
     * 申请ID（主键）
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 申请编号（唯一）
     */
    @Column(name = "application_no", unique = true, nullable = false, length = 50)
    private String applicationNo;

    /**
     * 宠物ID
     */
    @Column(name = "pet_id", nullable = false)
    private Long petId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", insertable = false, updatable = false)
    private Pet pet;

    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", insertable = false, updatable = false)
    private User applicant;

    @Column(name = "application_reason", nullable = false, columnDefinition = "TEXT")
    private String applicationReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "housing_type", nullable = false)
    private HousingType housingType;

    @Column(name = "housing_description", columnDefinition = "TEXT")
    private String housingDescription;

    @Column(name = "id_card_front_url", nullable = false, length = 500)
    private String idCardFrontUrl;

    @Column(name = "id_card_back_url", nullable = false, length = 500)
    private String idCardBackUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_method", nullable = false)
    private DeliveryMethod deliveryMethod = DeliveryMethod.SELF_PICKUP;

    @Column(name = "delivery_address", length = 500)
    private String deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_status", nullable = false)
    private ApplicationStatus applicationStatus = ApplicationStatus.PENDING;

    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    @Column(name = "cancel_reason", columnDefinition = "TEXT")
    private String cancelReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (applicationNo == null) {
            applicationNo = generateApplicationNo();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    private String generateApplicationNo() {
        return "AD" + System.currentTimeMillis() + String.format("%04d", id != null ? id % 10000 : 0);
    }

    public enum HousingType {
        OWNED, RENTED, OTHER
    }

    public enum DeliveryMethod {
        EXPRESS, SELF_PICKUP
    }

    public enum ApplicationStatus {
        PENDING, APPROVED, REJECTED, CANCELLED
    }
}
