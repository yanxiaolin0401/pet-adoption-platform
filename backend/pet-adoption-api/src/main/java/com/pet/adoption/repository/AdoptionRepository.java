package com.pet.adoption.repository;

import com.pet.adoption.entity.AdoptionApplication;
import com.pet.adoption.entity.AdoptionApplication.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdoptionRepository extends JpaRepository<AdoptionApplication, Long> {

    @Query("SELECT a FROM AdoptionApplication a JOIN FETCH a.pet JOIN FETCH a.applicant WHERE a.applicationNo = :applicationNo")
    Optional<AdoptionApplication> findByApplicationNo(@Param("applicationNo") String applicationNo);

    @Query("SELECT a FROM AdoptionApplication a JOIN FETCH a.pet JOIN FETCH a.applicant WHERE a.applicantId = :applicantId")
    List<AdoptionApplication> findByApplicantId(@Param("applicantId") Long applicantId);

    @Query("SELECT a FROM AdoptionApplication a JOIN FETCH a.pet JOIN FETCH a.applicant WHERE a.petId = :petId")
    List<AdoptionApplication> findByPetId(@Param("petId") Long petId);

    @Query("SELECT a FROM AdoptionApplication a JOIN FETCH a.pet JOIN FETCH a.applicant WHERE a.applicationStatus = :status")
    Page<AdoptionApplication> findByApplicationStatus(@Param("status") ApplicationStatus status, Pageable pageable);

    @Query("SELECT a FROM AdoptionApplication a JOIN FETCH a.pet JOIN FETCH a.applicant WHERE a.applicantId = :applicantId ORDER BY a.createdAt DESC")
    Page<AdoptionApplication> findByApplicantIdOrderByCreatedAtDesc(@Param("applicantId") Long applicantId, Pageable pageable);

    @Query("SELECT a FROM AdoptionApplication a JOIN FETCH a.pet JOIN FETCH a.applicant WHERE a.id = :id")
    Optional<AdoptionApplication> findByIdWithPetAndApplicant(@Param("id") Long id);

    @Query("SELECT COUNT(a) FROM AdoptionApplication a WHERE a.applicationStatus = :status")
    long countByStatus(@Param("status") ApplicationStatus status);

    @Query("SELECT a FROM AdoptionApplication a JOIN FETCH a.pet WHERE a.applicantId = :applicantId ORDER BY a.createdAt DESC")
    List<AdoptionApplication> findByApplicantIdWithPet(@Param("applicantId") Long applicantId);

    @Query("SELECT a FROM AdoptionApplication a JOIN FETCH a.pet JOIN FETCH a.applicant ORDER BY a.createdAt DESC")
    Page<AdoptionApplication> findAllWithPetAndApplicant(Pageable pageable);

    boolean existsByPetIdAndApplicantIdAndApplicationStatus(Long petId, Long applicantId, ApplicationStatus status);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM AdoptionApplication a WHERE a.petId = :petId AND a.applicantId = :applicantId AND a.applicationStatus IN :statuses")
    boolean existsByPetIdAndApplicantIdAndStatusIn(@Param("petId") Long petId, @Param("applicantId") Long applicantId, @Param("statuses") List<ApplicationStatus> statuses);

    @Query("SELECT COUNT(a) FROM AdoptionApplication a WHERE a.applicantId = :applicantId AND a.applicationStatus = :status")
    long countByApplicantIdAndApplicationStatus(@Param("applicantId") Long applicantId, @Param("status") ApplicationStatus status);
}