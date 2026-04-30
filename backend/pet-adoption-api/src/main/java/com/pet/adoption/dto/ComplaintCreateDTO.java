package com.pet.adoption.dto;

import com.pet.adoption.entity.Complaint.ComplaintType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComplaintCreateDTO {
    @NotNull(message = "投诉类型不能为空")
    private ComplaintType complaintType;

    @NotBlank(message = "投诉内容不能为空")
    private String content;
}