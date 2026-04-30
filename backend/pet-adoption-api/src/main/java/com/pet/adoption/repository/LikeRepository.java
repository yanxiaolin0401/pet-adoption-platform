package com.pet.adoption.repository;

import com.pet.adoption.entity.Like;
import com.pet.adoption.entity.Like.TargetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByUserIdAndTargetTypeAndTargetId(Long userId, TargetType targetType, Long targetId);

    boolean existsByUserIdAndTargetTypeAndTargetId(Long userId, TargetType targetType, Long targetId);

    long countByTargetTypeAndTargetId(TargetType targetType, Long targetId);

    @Query("DELETE FROM Like l WHERE l.targetType = :type AND l.targetId = :id")
    void deleteByTargetTypeAndTargetId(@Param("type") TargetType type, @Param("id") Long id);
}