package com.pet.adoption.repository;

import com.pet.adoption.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    Page<OperationLog> findByModule(String module, Pageable pageable);

    Page<OperationLog> findByAction(String action, Pageable pageable);

    Page<OperationLog> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT o FROM OperationLog o WHERE " +
            "(:module IS NULL OR o.module = :module) AND " +
            "(:action IS NULL OR o.action = :action) AND " +
            "(:userId IS NULL OR o.userId = :userId) " +
            "ORDER BY o.createdAt DESC")
    Page<OperationLog> findAllWithFilters(
            @Param("module") String module,
            @Param("action") String action,
            @Param("userId") Long userId,
            Pageable pageable);

    @Query("SELECT DISTINCT o.module FROM OperationLog o")
    List<String> findAllModules();

    @Query("SELECT DISTINCT o.action FROM OperationLog o")
    List<String> findAllActions();
}