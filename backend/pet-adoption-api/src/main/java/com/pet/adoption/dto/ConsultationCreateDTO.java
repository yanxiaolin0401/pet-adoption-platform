package com.pet.adoption.dto;

import com.pet.adoption.entity.Consultation.ConsultType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConsultationCreateDTO {
    @NotNull(message = "咨询类型不能为空")
    private ConsultType consultType;

    @NotBlank(message = "咨询内容不能为空")
    private String content;
}