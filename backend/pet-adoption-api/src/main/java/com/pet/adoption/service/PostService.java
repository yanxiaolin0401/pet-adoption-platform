package com.pet.adoption.service;

import com.pet.adoption.dto.CommentCreateDTO;
import com.pet.adoption.dto.CommentDTO;
import com.pet.adoption.dto.PostCreateDTO;
import com.pet.adoption.dto.PostDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostService {

    PostDTO getById(Long id, Long currentUserId);

    PostDTO getPublishedById(Long id, Long currentUserId);

    Page<PostDTO> getPublishedList(String category, Pageable pageable);

    List<PostDTO> getHotPosts(int limit);

    PostDTO create(Long userId, PostCreateDTO dto);

    PostDTO update(Long id, Long userId, PostCreateDTO dto);

    void delete(Long id, Long userId);

    void adminDelete(Long id);

    boolean toggleLike(Long postId, Long userId);

    void incrementViewCount(Long id);
}