package com.pet.adoption.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 宠物实体类
 *
 * @author sunhui
 * @since 1.0.0
 */
@Entity
@Table(name = "pets")
@Data
public class Pet {

    /**
     * 宠物ID（主键）
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 宠物名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 物种（CAT-猫，DOG-狗，OTHER-其他）
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Species species;

    /**
     * 品种
     */
    @Column(length = 100)
    private String breed;

    /**
     * 年龄（月）
     */
    private Integer age;

    /**
     * 性别（MALE-公，FEMALE-母）
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gender gender;

    /**
     * 体重（kg）
     */
    private Double weight;

    /**
     * 健康状况（HEALTHY-健康，RECOVERING-恢复中，CHRONIC-慢性病）
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private HealthStatus healthStatus = HealthStatus.HEALTHY;

    /**
     * 领养状态（AVAILABLE-可领养，ADOPTED-已领养，PENDING-审核中）
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private AdoptionStatus adoptionStatus = AdoptionStatus.AVAILABLE;

    /**
     * 是否已绝育
     */
    private Boolean isSterilized = false;

    /**
     * 是否已接种疫苗
     */
    private Boolean isVaccinated = false;

    /**
     * 性格描述
     */
    @Lob
    private String personality;

    /**
     * 背景故事
     */
    @Lob
    private String backstory;

    /**
     * 封面图片URL
     */
    @Column(length = 500)
    private String coverImageUrl;

    /**
     * 浏览量
     */
    private Integer viewCount = 0;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 物种枚举
     */
    public enum Species {
        CAT,
        DOG,
        OTHER
    }

    /**
     * 性别枚举
     */
    public enum Gender {
        MALE,
        FEMALE
    }

    /**
     * 健康状况枚举
     */
    public enum HealthStatus {
        HEALTHY,
        RECOVERING,
        CHRONIC
    }

    /**
     * 领养状态枚举
     */
    public enum AdoptionStatus {
        AVAILABLE,
        ADOPTED,
        PENDING
    }
}
