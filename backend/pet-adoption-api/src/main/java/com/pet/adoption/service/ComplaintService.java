package com.pet.adoption.service;

import com.pet.adoption.dto.ComplaintCreateDTO;
import com.pet.adoption.dto.ComplaintDTO;
import com.pet.adoption.dto.ReplyDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ComplaintService {

    ComplaintDTO getById(Long id);

    List<ComplaintDTO> getByUserId(Long userId);

    Page<ComplaintDTO> getPendingList(Pageable pageable);

    Page<ComplaintDTO> getAllList(Pageable pageable);

    ComplaintDTO create(Long userId, ComplaintCreateDTO dto);

    ComplaintDTO reply(Long id, Long handlerId, ReplyDTO dto);

    void close(Long id);
}