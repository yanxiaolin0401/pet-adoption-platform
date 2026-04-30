package com.pet.adoption.repository;

import com.pet.adoption.entity.Post;
import com.pet.adoption.entity.Post.ForumCategory;
import com.pet.adoption.entity.Post.PostStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.status = :status")
    Page<Post> findByStatus(@Param("status") PostStatus status, Pageable pageable);

    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.status = :status AND p.forumCategory = :category")
    Page<Post> findByStatusAndForumCategory(@Param("status") PostStatus status, @Param("category") ForumCategory category, Pageable pageable);

    List<Post> findByStatusOrderByIsPinnedDescCreatedAtDesc(PostStatus status);

    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.id = :id")
    Optional<Post> findByIdWithUser(@Param("id") Long id);

    @Query("SELECT COUNT(p) FROM Post p WHERE p.status = :status")
    long countByStatus(@Param("status") PostStatus status);

    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.status = 'PUBLISHED' ORDER BY p.likeCount DESC")
    List<Post> findHotPosts(Pageable pageable);

    /**
     * 根据用户ID查询帖子
     */
    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.userId = :userId ORDER BY p.createdAt DESC")
    Page<Post> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);

    /**
     * 搜索帖子
     */
    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.status = 'PUBLISHED' AND (p.title LIKE %:keyword% OR p.content LIKE %:keyword%)")
    Page<Post> search(@Param("keyword") String keyword, Pageable pageable);
}