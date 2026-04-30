package com.pet.adoption.dto;

import lombok.Data;

/**
 * 用户偏好设置DTO
 */
@Data
public class UserPreferenceDTO {
    private String preferredSpecies;
    private String preferredBreed;
    private Integer preferredMinAge;
    private Integer preferredMaxAge;
    private String preferredGender;
}
