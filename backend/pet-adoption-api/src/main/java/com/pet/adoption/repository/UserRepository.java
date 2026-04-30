package com.pet.adoption.repository;

import com.pet.adoption.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户Repository接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByPhone(String phone);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    // ==================== 管理员查询 ====================

    /**
     * 根据角色查询
     */
    Page<User> findByRole(User.Role role, Pageable pageable);

    /**
     * 根据状态查询
     */
    Page<User> findByStatus(User.UserStatus status, Pageable pageable);

    /**
     * 根据角色和状态查询
     */
    Page<User> findByRoleAndStatus(User.Role role, User.UserStatus status, Pageable pageable);

    /**
     * 搜索用户
     */
    @Query("SELECT u FROM User u WHERE u.username LIKE %:keyword% OR u.nickname LIKE %:keyword%")
    Page<User> search(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 统计用户数量
     */
    long countByRole(User.Role role);

    long countByStatus(User.UserStatus status);
}