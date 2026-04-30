package com.pet.adoption.dto;

import com.pet.adoption.entity.AdoptionApplication.DeliveryMethod;
import com.pet.adoption.entity.AdoptionApplication.HousingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdoptionApplyDTO {
    @NotNull(message = "Pet ID is required")
    private Long petId;

    @NotBlank(message = "Application reason is required")
    private String applicationReason;

    @NotNull(message = "Housing type is required")
    private HousingType housingType;

    private String housingDescription;

    @NotBlank(message = "ID card front image is required")
    private String idCardFrontUrl;

    @NotBlank(message = "ID card back image is required")
    private String idCardBackUrl;

    @NotNull(message = "Delivery method is required")
    private DeliveryMethod deliveryMethod = DeliveryMethod.SELF_PICKUP;

    private String deliveryAddress;
}
