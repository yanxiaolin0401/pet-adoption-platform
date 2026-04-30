package com.pet.adoption.service;

import com.pet.adoption.dto.ConsultationCreateDTO;
import com.pet.adoption.dto.ConsultationDTO;
import com.pet.adoption.dto.ReplyDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ConsultationService {

    ConsultationDTO getById(Long id);

    List<ConsultationDTO> getByUserId(Long userId);

    Page<ConsultationDTO> getPendingList(Pageable pageable);

    Page<ConsultationDTO> getAllList(Pageable pageable);

    ConsultationDTO create(Long userId, ConsultationCreateDTO dto);

    ConsultationDTO reply(Long id, Long handlerId, ReplyDTO dto);

    void close(Long id);
}