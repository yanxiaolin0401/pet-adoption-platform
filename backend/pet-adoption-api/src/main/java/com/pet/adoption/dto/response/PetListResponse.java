package com.pet.adoption.dto.response;

import com.pet.adoption.entity.Pet;
import com.pet.adoption.entity.PetImage;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 宠物列表响应DTO
 *
 * @author sunhui
 * @since 1.0.0
 */
@Data
public class PetListResponse {

    /**
     * 宠物ID
     */
    private Long id;

    /**
     * 宠物名称
     */
    private String name;

    /**
     * 物种
     */
    private String species;

    /**
     * 品种
     */
    private String breed;

    /**
     * 年龄（月）
     */
    private Integer age;

    /**
     * 性别
     */
    private String gender;

    /**
     * 健康状况
     */
    private String healthStatus;

    /**
     * 领养状态
     */
    private String adoptionStatus;

    /**
     * 是否绝育
     */
    private Boolean isSterilized;

    /**
     * 封面图片URL
     */
    private String coverImageUrl;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 是否已收藏
     */
    private Boolean isFavorited;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 从Pet实体转换
     *
     * @param pet         Pet实体
     * @param coverImage   封面图片
     * @param isFavorited 是否已收藏
     * @return PetListResponse
     */
    public static PetListResponse fromEntity(Pet pet, PetImage coverImage, boolean isFavorited) {
        PetListResponse response = new PetListResponse();
        response.setId(pet.getId());
        response.setName(pet.getName());
        response.setSpecies(pet.getSpecies().name());
        response.setBreed(pet.getBreed());
        response.setAge(pet.getAge());
        response.setGender(pet.getGender().name());
        response.setHealthStatus(pet.getHealthStatus().name());
        response.setAdoptionStatus(pet.getAdoptionStatus().name());
        response.setIsSterilized(pet.getIsSterilized());
        response.setCoverImageUrl(pet.getCoverImageUrl());
        response.setViewCount(pet.getViewCount());
        response.setIsFavorited(isFavorited);
        response.setUpdatedAt(pet.getUpdatedAt());
        return response;
    }
}
