package com.pet.adoption.service;

import com.pet.adoption.dto.CommentCreateDTO;
import com.pet.adoption.dto.CommentDTO;
import java.util.List;

public interface CommentService {

    List<CommentDTO> getByPostId(Long postId, Long currentUserId);

    CommentDTO create(Long userId, CommentCreateDTO dto);

    void delete(Long id, Long userId);

    boolean toggleLike(Long commentId, Long userId);
}