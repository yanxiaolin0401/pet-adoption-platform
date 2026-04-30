package com.pet.adoption.repository;

import com.pet.adoption.entity.Article;
import com.pet.adoption.entity.Article.ArticleStatus;
import com.pet.adoption.entity.Article.ArticleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.status = :status")
    Page<Article> findByStatus(@Param("status") ArticleStatus status, Pageable pageable);

    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.status = :status AND a.articleType = :type")
    Page<Article> findByStatusAndArticleType(@Param("status") ArticleStatus status, @Param("type") ArticleType type, Pageable pageable);

    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.status = :status ORDER BY a.createdAt DESC")
    List<Article> findByStatusOrderByCreatedAtDesc(@Param("status") ArticleStatus status);

    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.id = :id")
    Optional<Article> findByIdWithAuthor(@Param("id") Long id);

    @Query("SELECT COUNT(a) FROM Article a WHERE a.status = :status")
    long countByStatus(@Param("status") ArticleStatus status);

    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.status = 'PUBLISHED' ORDER BY a.viewCount DESC")
    List<Article> findTopByViewCount(Pageable pageable);

    @Query("SELECT a FROM Article a JOIN FETCH a.author ORDER BY a.createdAt DESC")
    Page<Article> findAllWithAuthor(Pageable pageable);
}