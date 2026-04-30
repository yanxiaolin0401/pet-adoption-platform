package com.pet.adoption.dto.request;

import com.pet.adoption.entity.Pet;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 创建宠物请求DTO
 *
 * @author sunhui
 * @since 1.0.0
 */
@Data
public class PetCreateRequest {

    /**
     * 宠物名称
     */
    @NotBlank(message = "宠物名称不能为空")
    @Size(max = 100, message = "名称不能超过100个字符")
    private String name;

    /**
     * 物种
     */
    @NotNull(message = "物种不能为空")
    private Pet.Species species;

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
     * 性别
     */
    @NotNull(message = "性别不能为空")
    private Pet.Gender gender;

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

    /**
     * 封面图片URL（前端上传后传入）
     */
    private String coverImageUrl;

    /**
     * 图片URL列表（前端上传后传入）
     */
    private List<String> imageUrls;
}
