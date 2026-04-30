package com.pet.adoption.service;

import com.pet.adoption.dto.ArticleCreateDTO;
import com.pet.adoption.dto.ArticleDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ArticleService {

    ArticleDTO getById(Long id);

    ArticleDTO getPublishedById(Long id);

    Page<ArticleDTO> getPublishedList(Pageable pageable);

    Page<ArticleDTO> getPublishedListByType(String type, Pageable pageable);

    Page<ArticleDTO> getAllList(Pageable pageable);

    List<ArticleDTO> getHotArticles(int limit);

    ArticleDTO create(Long authorId, ArticleCreateDTO dto);

    ArticleDTO update(Long id, ArticleCreateDTO dto);

    ArticleDTO publish(Long id);

    ArticleDTO unpublish(Long id);

    void delete(Long id);

    void incrementViewCount(Long id);

    long countPublished();
}