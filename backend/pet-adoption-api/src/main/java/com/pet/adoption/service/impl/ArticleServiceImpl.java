package com.pet.adoption.service.impl;

import com.pet.adoption.dto.ArticleCreateDTO;
import com.pet.adoption.dto.ArticleDTO;
import com.pet.adoption.entity.Article;
import com.pet.adoption.entity.Article.ArticleStatus;
import com.pet.adoption.entity.Article.ArticleType;
import com.pet.adoption.entity.User;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.ArticleRepository;
import com.pet.adoption.repository.UserRepository;
import com.pet.adoption.service.ArticleService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;

    @Override
    public ArticleDTO getById(Long id) {
        Article article = articleRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));
        return toDTO(article);
    }

    @Override
    public ArticleDTO getPublishedById(Long id) {
        Article article = articleRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));

        if (article.getStatus() != ArticleStatus.PUBLISHED) {
            throw new BusinessException("文章不存在或未发布");
        }

        return toDTO(article);
    }

    @Override
    public Page<ArticleDTO> getPublishedList(Pageable pageable) {
        return articleRepository.findByStatus(ArticleStatus.PUBLISHED, pageable)
                .map(this::toDTO);
    }

    @Override
    public Page<ArticleDTO> getPublishedListByType(String type, Pageable pageable) {
        try {
            ArticleType articleType = ArticleType.valueOf(type.toUpperCase());
            return articleRepository.findByStatusAndArticleType(ArticleStatus.PUBLISHED, articleType, pageable)
                    .map(this::toDTO);
        } catch (IllegalArgumentException e) {
            return getPublishedList(pageable);
        }
    }

    @Override
    public Page<ArticleDTO> getAllList(Pageable pageable) {
        return articleRepository.findAllWithAuthor(pageable)
                .map(this::toDTO);
    }

    @Override
    public List<ArticleDTO> getHotArticles(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "viewCount"));
        return articleRepository.findTopByViewCount(pageable).stream()
                .filter(a -> a.getStatus() == ArticleStatus.PUBLISHED)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ArticleDTO create(Long authorId, ArticleCreateDTO dto) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setAuthorId(authorId);
        article.setArticleType(dto.getArticleType());
        article.setCoverImageUrl(dto.getCoverImageUrl());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());
        article.setStatus(ArticleStatus.DRAFT);
        article.setViewCount(0);

        Article saved = articleRepository.save(article);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public ArticleDTO update(Long id, ArticleCreateDTO dto) {
        Article article = articleRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));

        article.setTitle(dto.getTitle());
        article.setArticleType(dto.getArticleType());
        article.setCoverImageUrl(dto.getCoverImageUrl());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());

        Article saved = articleRepository.save(article);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public ArticleDTO publish(Long id) {
        Article article = articleRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));

        article.setStatus(ArticleStatus.PUBLISHED);
        Article saved = articleRepository.save(article);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public ArticleDTO unpublish(Long id) {
        Article article = articleRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));

        article.setStatus(ArticleStatus.DRAFT);
        Article saved = articleRepository.save(article);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new BusinessException("文章不存在");
        }
        articleRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void incrementViewCount(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));
        article.setViewCount(article.getViewCount() + 1);
        articleRepository.save(article);
    }

    @Override
    public long countPublished() {
        return articleRepository.countByStatus(ArticleStatus.PUBLISHED);
    }

    private ArticleDTO toDTO(Article article) {
        ArticleDTO dto = new ArticleDTO();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setAuthorId(article.getAuthorId());
        dto.setCoverImageUrl(article.getCoverImageUrl());
        dto.setSummary(article.getSummary());
        dto.setContent(article.getContent());
        dto.setArticleType(article.getArticleType());
        dto.setStatus(article.getStatus());
        dto.setViewCount(article.getViewCount());
        dto.setCreatedAt(article.getCreatedAt());
        dto.setUpdatedAt(article.getUpdatedAt());

        if (article.getAuthor() != null) {
            dto.setAuthorName(article.getAuthor().getNickname() != null ?
                    article.getAuthor().getNickname() : article.getAuthor().getUsername());
        }

        return dto;
    }
}