package com.pet.adoption.repository;

import com.pet.adoption.entity.DatabaseBackup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DatabaseBackupRepository extends JpaRepository<DatabaseBackup, Long> {

    Page<DatabaseBackup> findAllByOrderByCreatedAtDesc(Pageable pageable);
}