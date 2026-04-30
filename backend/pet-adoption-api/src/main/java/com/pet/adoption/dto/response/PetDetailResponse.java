package com.pet.adoption.dto.response;

import com.pet.adoption.entity.Pet;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 宠物详情响应DTO
 *
 * @author sunhui
 * @since 1.0.0
 */
@Data
public class PetDetailResponse {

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
     * 体重（kg）
     */
    private Double weight;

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
     * 是否接种
     */
    private Boolean isVaccinated;

    /**
     * 性格描述
     */
    private String personality;

    /**
     * 背景故事
     */
    private String backstory;

    /**
     * 封面图片URL
     */
    private String coverImageUrl;

    /**
     * 图片列表URL
     */
    private List<String> imageUrls;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 是否已收藏
     */
    private Boolean isFavorited;

    /**
     * 从Pet实体转换
     *
     * @param pet          Pet实体
     * @param imageUrls   图片URL列表
     * @param isFavorited 是否已收藏
     * @return PetDetailResponse
     */
    public static PetDetailResponse fromEntity(Pet pet, List<String> imageUrls, boolean isFavorited) {
        PetDetailResponse response = new PetDetailResponse();
        response.setId(pet.getId());
        response.setName(pet.getName());
        response.setSpecies(pet.getSpecies().name());
        response.setBreed(pet.getBreed());
        response.setAge(pet.getAge());
        response.setGender(pet.getGender().name());
        response.setWeight(pet.getWeight());
        response.setHealthStatus(pet.getHealthStatus().name());
        response.setAdoptionStatus(pet.getAdoptionStatus().name());
        response.setIsSterilized(pet.getIsSterilized());
        response.setIsVaccinated(pet.getIsVaccinated());
        response.setPersonality(pet.getPersonality());
        response.setBackstory(pet.getBackstory());
        response.setCoverImageUrl(pet.getCoverImageUrl());
        response.setImageUrls(imageUrls);
        response.setCreatedAt(pet.getCreatedAt());
        response.setUpdatedAt(pet.getUpdatedAt());
        response.setIsFavorited(isFavorited);
        return response;
    }
}
