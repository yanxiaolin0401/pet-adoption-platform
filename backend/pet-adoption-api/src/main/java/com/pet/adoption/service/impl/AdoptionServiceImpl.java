package com.pet.adoption.service.impl;

import com.pet.adoption.dto.AdoptionApplyDTO;
import com.pet.adoption.dto.AdoptionDTO;
import com.pet.adoption.dto.AdoptionReviewDTO;
import com.pet.adoption.entity.AdoptionApplication;
import com.pet.adoption.entity.AdoptionApplication.ApplicationStatus;
import com.pet.adoption.entity.AdoptionApplication.DeliveryMethod;
import com.pet.adoption.entity.Pet;
import com.pet.adoption.entity.User;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.AdoptionRepository;
import com.pet.adoption.repository.PetRepository;
import com.pet.adoption.repository.UserRepository;
import com.pet.adoption.service.AdoptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdoptionServiceImpl implements AdoptionService {

    private final AdoptionRepository adoptionRepository;
    private final PetRepository petRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AdoptionDTO apply(Long applicantId, AdoptionApplyDTO dto) {
        Pet pet = petRepository.findById(dto.getPetId())
                .orElseThrow(() -> new BusinessException("Pet not found"));

        if (pet.getAdoptionStatus() != Pet.AdoptionStatus.AVAILABLE) {
            throw new BusinessException("Pet is not available for adoption");
        }

        if (hasPendingOrApproved(dto.getPetId(), applicantId)) {
            throw new BusinessException("You have already submitted an application");
        }

        User applicant = userRepository.findById(applicantId)
                .orElseThrow(() -> new BusinessException("User not found"));

        AdoptionApplication application = new AdoptionApplication();
        application.setPetId(dto.getPetId());
        application.setApplicantId(applicantId);
        application.setApplicationReason(dto.getApplicationReason());
        application.setHousingType(dto.getHousingType());
        application.setHousingDescription(dto.getHousingDescription());
        application.setIdCardFrontUrl(dto.getIdCardFrontUrl());
        application.setIdCardBackUrl(dto.getIdCardBackUrl());
        application.setDeliveryMethod(dto.getDeliveryMethod());
        application.setDeliveryAddress(normalizeDeliveryAddress(dto.getDeliveryMethod(), dto.getDeliveryAddress()));
        application.setApplicationNo(generateApplicationNo());
        application.setApplicationStatus(ApplicationStatus.PENDING);

        // 将宠物状态改为审核中
        pet.setAdoptionStatus(Pet.AdoptionStatus.PENDING);
        petRepository.save(pet);

        AdoptionApplication saved = adoptionRepository.save(application);
        return toDTO(saved, pet, applicant);
    }

    @Override
    public AdoptionDTO getById(Long id) {
        AdoptionApplication application = adoptionRepository.findByIdWithPetAndApplicant(id)
                .orElseThrow(() -> new BusinessException("Application not found"));
        return toDTO(application, application.getPet(), application.getApplicant());
    }

    @Override
    public AdoptionDTO getByApplicationNo(String applicationNo) {
        AdoptionApplication application = adoptionRepository.findByApplicationNo(applicationNo)
                .orElseThrow(() -> new BusinessException("Application not found"));
        return toDTO(application);
    }

    @Override
    public Page<AdoptionDTO> getMyApplications(Long applicantId, Pageable pageable) {
        return adoptionRepository.findByApplicantIdOrderByCreatedAtDesc(applicantId, pageable)
                .map(this::toDTO);
    }

    @Override
    public List<AdoptionDTO> getMyApplicationsWithPet(Long applicantId) {
        return adoptionRepository.findByApplicantIdWithPet(applicantId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AdoptionDTO> getPendingApplications(Pageable pageable) {
        return adoptionRepository.findByApplicationStatus(ApplicationStatus.PENDING, pageable)
                .map(this::toDTO);
    }

    @Override
    public Page<AdoptionDTO> getApplicationsByStatus(ApplicationStatus status, Pageable pageable) {
        return adoptionRepository.findByApplicationStatus(status, pageable)
                .map(this::toDTO);
    }

    @Override
    public Page<AdoptionDTO> getAllApplications(Pageable pageable) {
        return adoptionRepository.findAllWithPetAndApplicant(pageable)
                .map(this::toDTO);
    }

    @Override
    @Transactional
    public AdoptionDTO approve(Long applicationId, Long reviewerId, AdoptionReviewDTO dto) {
        AdoptionApplication application = adoptionRepository.findByIdWithPetAndApplicant(applicationId)
                .orElseThrow(() -> new BusinessException("Application not found"));

        if (application.getApplicationStatus() != ApplicationStatus.PENDING) {
            throw new BusinessException("Application has already been reviewed");
        }

        Pet pet = application.getPet();
        // 宠物状态应该是PENDING（有待审核申请）或AVAILABLE（可领养）
        if (pet.getAdoptionStatus() != Pet.AdoptionStatus.PENDING
                && pet.getAdoptionStatus() != Pet.AdoptionStatus.AVAILABLE) {
            throw new BusinessException("Pet has been adopted or is unavailable");
        }

        application.setApplicationStatus(ApplicationStatus.APPROVED);
        application.setReviewNotes(dto.getReviewNotes());

        pet.setAdoptionStatus(Pet.AdoptionStatus.ADOPTED);
        petRepository.save(pet);

        AdoptionApplication saved = adoptionRepository.save(application);
        return toDTO(saved, pet, application.getApplicant());
    }

    @Override
    @Transactional
    public AdoptionDTO reject(Long applicationId, Long reviewerId, AdoptionReviewDTO dto) {
        AdoptionApplication application = adoptionRepository.findByIdWithPetAndApplicant(applicationId)
                .orElseThrow(() -> new BusinessException("Application not found"));

        if (application.getApplicationStatus() != ApplicationStatus.PENDING) {
            throw new BusinessException("Application has already been reviewed");
        }

        application.setApplicationStatus(ApplicationStatus.REJECTED);
        application.setReviewNotes(dto.getReviewNotes());

        // 将宠物状态恢复为可领养
        Pet pet = application.getPet();
        if (pet != null && pet.getAdoptionStatus() == Pet.AdoptionStatus.PENDING) {
            pet.setAdoptionStatus(Pet.AdoptionStatus.AVAILABLE);
            petRepository.save(pet);
        }

        AdoptionApplication saved = adoptionRepository.save(application);
        return toDTO(saved, application.getPet(), application.getApplicant());
    }

    @Override
    @Transactional
    public AdoptionDTO cancel(Long applicationId, Long applicantId, String cancelReason) {
        AdoptionApplication application = adoptionRepository.findByIdWithPetAndApplicant(applicationId)
                .orElseThrow(() -> new BusinessException("Application not found"));

        if (!Objects.equals(application.getApplicantId(), applicantId)) {
            throw new BusinessException("You can only cancel your own application");
        }

        if (application.getApplicationStatus() != ApplicationStatus.PENDING) {
            throw new BusinessException("Only pending applications can be cancelled");
        }

        application.setApplicationStatus(ApplicationStatus.CANCELLED);
        application.setCancelReason(trimToNull(cancelReason));

        Pet pet = application.getPet();
        if (pet != null && pet.getAdoptionStatus() == Pet.AdoptionStatus.PENDING) {
            pet.setAdoptionStatus(Pet.AdoptionStatus.AVAILABLE);
            petRepository.save(pet);
        }

        AdoptionApplication saved = adoptionRepository.save(application);
        return toDTO(saved, application.getPet(), application.getApplicant());
    }

    @Override
    public String getAgreement(Long applicationId, Long applicantId) {
        AdoptionApplication application = adoptionRepository.findByIdWithPetAndApplicant(applicationId)
                .orElseThrow(() -> new BusinessException("Application not found"));

        if (!Objects.equals(application.getApplicantId(), applicantId)) {
            throw new BusinessException("No permission to view this agreement");
        }

        if (application.getApplicationStatus() != ApplicationStatus.APPROVED) {
            throw new BusinessException("Agreement is available only after approval");
        }

        return buildAgreementContent(application, application.getPet(), application.getApplicant());
    }

    @Override
    public boolean hasApplied(Long petId, Long applicantId) {
        return adoptionRepository.existsByPetIdAndApplicantIdAndApplicationStatus(
                petId, applicantId, ApplicationStatus.PENDING);
    }

    @Override
    public boolean hasPendingOrApproved(Long petId, Long applicantId) {
        return adoptionRepository.existsByPetIdAndApplicantIdAndStatusIn(
                petId, applicantId, List.of(ApplicationStatus.PENDING, ApplicationStatus.APPROVED));
    }

    @Override
    public long countPending() {
        return adoptionRepository.countByStatus(ApplicationStatus.PENDING);
    }

    @Override
    public long countApproved() {
        return adoptionRepository.countByStatus(ApplicationStatus.APPROVED);
    }

    @Override
    public long countRejected() {
        return adoptionRepository.countByStatus(ApplicationStatus.REJECTED);
    }

    @Override
    public long countCancelled() {
        return adoptionRepository.countByStatus(ApplicationStatus.CANCELLED);
    }

    @Override
    public long countByApplicantAndStatus(Long applicantId, ApplicationStatus status) {
        return adoptionRepository.countByApplicantIdAndApplicationStatus(applicantId, status);
    }

    private String generateApplicationNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "AD" + timestamp + String.format("%04d", (int) (Math.random() * 10000));
    }

    private AdoptionDTO toDTO(AdoptionApplication app, Pet pet, User applicant) {
        AdoptionDTO dto = new AdoptionDTO();
        dto.setId(app.getId());
        dto.setApplicationNo(app.getApplicationNo());
        dto.setPetId(app.getPetId());
        dto.setApplicantId(app.getApplicantId());
        dto.setApplicationReason(app.getApplicationReason());
        dto.setHousingType(app.getHousingType());
        dto.setHousingDescription(app.getHousingDescription());
        dto.setIdCardFrontUrl(app.getIdCardFrontUrl());
        dto.setIdCardBackUrl(app.getIdCardBackUrl());
        dto.setDeliveryMethod(app.getDeliveryMethod());
        dto.setDeliveryAddress(app.getDeliveryAddress());
        dto.setApplicationStatus(app.getApplicationStatus());
        dto.setReviewNotes(app.getReviewNotes());
        dto.setCancelReason(app.getCancelReason());
        if (app.getApplicationStatus() == ApplicationStatus.APPROVED) {
            dto.setAgreementContent(buildAgreementContent(app, pet, applicant));
        }
        dto.setCreatedAt(app.getCreatedAt());
        dto.setUpdatedAt(app.getUpdatedAt());

        if (pet != null) {
            dto.setPetName(pet.getName());
            dto.setPetCoverImage(pet.getCoverImageUrl());
            dto.setPetSpecies(pet.getSpecies() != null ? pet.getSpecies().name() : null);
        }

        if (applicant != null) {
            dto.setApplicantName(applicant.getNickname() != null ? applicant.getNickname() : applicant.getUsername());
            dto.setApplicantPhone(applicant.getPhone());
        }

        return dto;
    }

    private AdoptionDTO toDTO(AdoptionApplication app) {
        Pet pet = app.getPetId() == null ? null : petRepository.findById(app.getPetId()).orElse(null);
        User applicant = app.getApplicantId() == null ? null : userRepository.findById(app.getApplicantId()).orElse(null);
        return toDTO(app, pet, applicant);
    }

    private String normalizeDeliveryAddress(DeliveryMethod deliveryMethod, String deliveryAddress) {
        DeliveryMethod method = deliveryMethod == null ? DeliveryMethod.SELF_PICKUP : deliveryMethod;
        if (method == DeliveryMethod.EXPRESS) {
            String trimmed = trimToNull(deliveryAddress);
            if (trimmed == null) {
                throw new BusinessException("Delivery address is required for EXPRESS");
            }
            return trimmed;
        }
        return null;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String buildAgreementContent(AdoptionApplication application, Pet pet, User applicant) {
        String applicantName = applicant == null ? ""
                : ((applicant.getNickname() != null && !applicant.getNickname().isBlank())
                ? applicant.getNickname() : applicant.getUsername());
        String petName = pet == null ? "" : pet.getName();
        String deliveryText = application.getDeliveryMethod() == DeliveryMethod.EXPRESS
                ? "Express Delivery (Address: " + (application.getDeliveryAddress() == null ? "N/A" : application.getDeliveryAddress()) + ")"
                : "Self Pickup";
        String signDate = (application.getUpdatedAt() != null ? application.getUpdatedAt() : LocalDateTime.now())
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        return "Pet Adoption Agreement\n"
                + "Application No: " + application.getApplicationNo() + "\n"
                + "Party A (Platform): Pet Adoption Platform\n"
                + "Party B (Adopter): " + applicantName + "\n"
                + "Pet Name: " + petName + "\n"
                + "Delivery Method: " + deliveryText + "\n\n"
                + "1. Party B shall provide stable and safe living conditions for the pet.\n"
                + "2. Party B shall not abandon, abuse, or sell the pet.\n"
                + "3. The platform can perform follow-up visits when necessary.\n"
                + "4. In case of breach, the platform may terminate adoption rights.\n\n"
                + "Date: " + signDate;
    }
}
