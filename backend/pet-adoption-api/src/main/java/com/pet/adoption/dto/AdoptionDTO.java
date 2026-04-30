package com.pet.adoption.dto;

import com.pet.adoption.entity.AdoptionApplication.ApplicationStatus;
import com.pet.adoption.entity.AdoptionApplication.DeliveryMethod;
import com.pet.adoption.entity.AdoptionApplication.HousingType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdoptionDTO {
    private Long id;
    private String applicationNo;
    private Long petId;
    private String petName;
    private String petCoverImage;
    private String petSpecies;
    private Long applicantId;
    private String applicantName;
    private String applicantPhone;
    private String applicationReason;
    private HousingType housingType;
    private String housingDescription;
    private String idCardFrontUrl;
    private String idCardBackUrl;
    private DeliveryMethod deliveryMethod;
    private String deliveryAddress;
    private ApplicationStatus applicationStatus;
    private String reviewNotes;
    private String cancelReason;
    private String agreementContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
