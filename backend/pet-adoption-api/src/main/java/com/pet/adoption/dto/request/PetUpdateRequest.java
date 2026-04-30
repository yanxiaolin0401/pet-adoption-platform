package com.pet.adoption.dto.request;

import com.pet.adoption.entity.Pet;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新宠物请求DTO
 *
 * @author sunhui
 * @since 1.0.0
 */
@Data
public class PetUpdateRequest {

    /**
     * 宠物名称
     */
    @Size(max = 100, message = "名称不能超过100个字符")
    private String name;

    /**
     * 品种
     */
    @Size(max = 100, message = "品种不能超过100个字符")
    private String breed;

    /**
     * 年龄（月）
     */
    private Integer age;

    /**
     * 体重（kg）
     */
    private Double weight;

    /**
     * 健康状况
     */
    private Pet.HealthStatus healthStatus;

    /**
     * 领养状态
     */
    private Pet.AdoptionStatus adoptionStatus;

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
    @Size(max = 500, message = "性格描述不能超过500个字符")
    private String personality;

    /**
     * 背景故事
     */
    private String backstory;
}
