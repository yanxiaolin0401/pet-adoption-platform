package com.pet.adoption.repository;

import com.pet.adoption.entity.User;
import com.pet.adoption.entity.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * 用户收藏Repository接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@Repository
public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long> {

    /**
     * 检查用户是否已收藏该宠物
     *
     * @param userId 用户ID
     * @param petId  宠物ID
     * @return 收藏记录
     */
    @Query("SELECT f FROM UserFavorite f JOIN FETCH f.pet WHERE f.user.id = :userId AND f.pet.id = :petId")
    Optional<UserFavorite> findByUserIdAndPetId(@Param("userId") Long userId, @Param("petId") Long petId);

    /**
     * 查找用户的所有收藏
     *
     * @param userId 用户ID
     * @return 收藏列表
     */
    @Query("SELECT f FROM UserFavorite f JOIN FETCH f.pet WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<UserFavorite> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    /**
     * 检查用户是否已收藏该宠物
     *
     * @param userId 用户ID
     * @param petId  宠物ID
     * @return true-已收藏 false-未收藏
     */
    default boolean existsByUserIdAndPetId(Long userId, Long petId) {
        return findByUserIdAndPetId(userId, petId).isPresent();
    }

    /**
     * 删除用户对宠物的收藏
     *
     * @param userId 用户ID
     * @param petId  宠物ID
     */
    void deleteByUserIdAndPetId(Long userId, Long petId);
}
