package com.pet.adoption.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdoptionReviewDTO {
    @NotBlank(message = "审核意见不能为空")
    private String reviewNotes;
}