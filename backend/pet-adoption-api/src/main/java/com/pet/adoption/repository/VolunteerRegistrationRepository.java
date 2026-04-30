package com.pet.adoption.repository;

import com.pet.adoption.entity.VolunteerRegistration;
import com.pet.adoption.entity.VolunteerRegistration.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 志愿活动报名Repository接口
 */
@Repository
public interface VolunteerRegistrationRepository extends JpaRepository<VolunteerRegistration, Long> {

    /**
     * 检查用户是否已报名
     */
    @Query("SELECT r FROM VolunteerRegistration r JOIN FETCH r.user WHERE r.articleId = :articleId AND r.userId = :userId")
    Optional<VolunteerRegistration> findByArticleIdAndUserId(@Param("articleId") Long articleId, @Param("userId") Long userId);

    /**
     * 获取某活动的所有报名
     */
    @Query("SELECT r FROM VolunteerRegistration r JOIN FETCH r.user WHERE r.articleId = :articleId ORDER BY r.createdAt DESC")
    List<VolunteerRegistration> findByArticleId(@Param("articleId") Long articleId);

    /**
     * 获取用户的报名记录
     */
    @Query("SELECT r FROM VolunteerRegistration r JOIN FETCH r.user WHERE r.userId = :userId ORDER BY r.createdAt DESC")
    List<VolunteerRegistration> findByUserId(@Param("userId") Long userId);

    /**
     * 统计某活动的报名人数
     */
    long countByArticleIdAndStatus(Long articleId, RegistrationStatus status);

    /**
     * 检查是否已报名
     */
    boolean existsByArticleIdAndUserId(Long articleId, Long userId);
}
