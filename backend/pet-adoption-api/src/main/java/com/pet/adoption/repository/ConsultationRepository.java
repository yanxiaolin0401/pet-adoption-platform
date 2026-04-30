package com.pet.adoption.repository;

import com.pet.adoption.entity.Consultation;
import com.pet.adoption.entity.Consultation.ConsultStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    @Query("SELECT c FROM Consultation c JOIN FETCH c.user WHERE c.userId = :userId ORDER BY c.createdAt DESC")
    List<Consultation> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    @Query("SELECT c FROM Consultation c JOIN FETCH c.user LEFT JOIN FETCH c.handler WHERE c.status = :status")
    Page<Consultation> findByStatus(@Param("status") ConsultStatus status, Pageable pageable);

    @Query("SELECT c FROM Consultation c JOIN FETCH c.user LEFT JOIN FETCH c.handler WHERE c.id = :id")
    Optional<Consultation> findByIdWithUser(@Param("id") Long id);

    @Query("SELECT c FROM Consultation c JOIN FETCH c.user LEFT JOIN FETCH c.handler ORDER BY c.createdAt DESC")
    Page<Consultation> findAllWithUser(Pageable pageable);

    long countByStatus(ConsultStatus status);
}