package com.pet.adoption.repository;

import com.pet.adoption.entity.Complaint;
import com.pet.adoption.entity.Complaint.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    @Query("SELECT c FROM Complaint c JOIN FETCH c.user LEFT JOIN FETCH c.handler WHERE c.id = :id")
    Optional<Complaint> findByIdWithUser(@Param("id") Long id);

    @Query("SELECT c FROM Complaint c JOIN FETCH c.user WHERE c.userId = :userId ORDER BY c.createdAt DESC")
    List<Complaint> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    @Query("SELECT c FROM Complaint c JOIN FETCH c.user LEFT JOIN FETCH c.handler WHERE c.status = :status")
    Page<Complaint> findByStatus(@Param("status") ComplaintStatus status, Pageable pageable);

    @Query("SELECT c FROM Complaint c JOIN FETCH c.user LEFT JOIN FETCH c.handler ORDER BY c.createdAt DESC")
    Page<Complaint> findAllWithUser(Pageable pageable);

    long countByStatus(ComplaintStatus status);
}