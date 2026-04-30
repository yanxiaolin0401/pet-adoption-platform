package com.pet.adoption.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 宠物图片实体类
 *
 * @author sunhui
 * @since 1.0.0
 */
@Entity
@Table(name = "pet_images")
@Data
public class PetImage {

    /**
     * 图片ID（主键）
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 宠物ID（外键）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    /**
     * 图片URL
     */
    @Column(nullable = false, length = 500)
    private String imageUrl;

    /**
     * 排序（数值越小越靠前）
     */
    @Column(nullable = false)
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
