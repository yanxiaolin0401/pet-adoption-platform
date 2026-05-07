package com.pet.adoption.service;

import com.pet.adoption.dto.AdoptionApplyDTO;
import com.pet.adoption.dto.AdoptionDTO;
import com.pet.adoption.dto.AdoptionReviewDTO;
import com.pet.adoption.entity.AdoptionApplication.ApplicationStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdoptionService {

    AdoptionDTO apply(Long applicantId, AdoptionApplyDTO dto);

    AdoptionDTO getById(Long id);

    AdoptionDTO getByApplicationNo(String applicationNo);

    Page<AdoptionDTO> getMyApplications(Long applicantId, Pageable pageable);

    List<AdoptionDTO> getMyApplicationsWithPet(Long applicantId);

    Page<AdoptionDTO> getPendingApplications(Pageable pageable);

    Page<AdoptionDTO> getApplicationsByStatus(ApplicationStatus status, Pageable pageable);

    Page<AdoptionDTO> getAllApplications(Pageable pageable);

    AdoptionDTO approve(Long applicationId, Long reviewerId, AdoptionReviewDTO dto);

    AdoptionDTO reject(Long applicationId, Long reviewerId, AdoptionReviewDTO dto);

    AdoptionDTO cancel(Long applicationId, Long applicantId, String cancelReason);

    String getAgreement(Long applicationId, Long applicantId);

    boolean hasApplied(Long petId, Long applicantId);

    boolean hasPendingOrApproved(Long petId, Long applicantId);

    long countPending();

    long countApproved();

    long countRejected();

    long countCancelled();

    long countByApplicantAndStatus(Long applicantId, ApplicationStatus status);
}
