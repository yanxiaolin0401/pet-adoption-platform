package com.pet.adoption.service.impl;

import com.pet.adoption.dto.ConsultationCreateDTO;
import com.pet.adoption.dto.ConsultationDTO;
import com.pet.adoption.dto.ReplyDTO;
import com.pet.adoption.entity.Consultation;
import com.pet.adoption.entity.Consultation.ConsultStatus;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.ConsultationRepository;
import com.pet.adoption.service.ConsultationService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository consultationRepository;

    @Override
    public ConsultationDTO getById(Long id) {
        Consultation consultation = consultationRepository.findByIdWithUser(id)
                .orElseThrow(() -> new BusinessException("咨询不存在"));
        return toDTO(consultation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsultationDTO> getByUserId(Long userId) {
        return consultationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ConsultationDTO> getPendingList(Pageable pageable) {
        return consultationRepository.findByStatus(ConsultStatus.PENDING, pageable)
                .map(this::toDTO);
    }

    @Override
    public Page<ConsultationDTO> getAllList(Pageable pageable) {
        return consultationRepository.findAllWithUser(pageable)
                .map(this::toDTO);
    }

    @Override
    @Transactional
    public ConsultationDTO create(Long userId, ConsultationCreateDTO dto) {
        Consultation consultation = new Consultation();
        consultation.setUserId(userId);
        consultation.setConsultType(dto.getConsultType());
        consultation.setContent(dto.getContent());
        consultation.setStatus(ConsultStatus.PENDING);

        Consultation saved = consultationRepository.save(consultation);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public ConsultationDTO reply(Long id, Long handlerId, ReplyDTO dto) {
        Consultation consultation = consultationRepository.findByIdWithUser(id)
                .orElseThrow(() -> new BusinessException("咨询不存在"));

        consultation.setHandlerId(handlerId);
        consultation.setReplyContent(dto.getReplyContent());
        consultation.setStatus(ConsultStatus.REPLIED);

        Consultation saved = consultationRepository.save(consultation);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public void close(Long id) {
        Consultation consultation = consultationRepository.findByIdWithUser(id)
                .orElseThrow(() -> new BusinessException("咨询不存在"));
        consultation.setStatus(ConsultStatus.CLOSED);
        consultationRepository.save(consultation);
    }

    private ConsultationDTO toDTO(Consultation consultation) {
        ConsultationDTO dto = new ConsultationDTO();
        dto.setId(consultation.getId());
        dto.setUserId(consultation.getUserId());
        dto.setConsultType(consultation.getConsultType());
        dto.setContent(consultation.getContent());
        dto.setStatus(consultation.getStatus());
        dto.setHandlerId(consultation.getHandlerId());
        dto.setReplyContent(consultation.getReplyContent());
        dto.setCreatedAt(consultation.getCreatedAt());
        dto.setUpdatedAt(consultation.getUpdatedAt());

        if (consultation.getUser() != null) {
            dto.setUserName(consultation.getUser().getNickname() != null ?
                    consultation.getUser().getNickname() : consultation.getUser().getUsername());
            dto.setUserPhone(consultation.getUser().getPhone());
        }

        if (consultation.getHandler() != null) {
            dto.setHandlerName(consultation.getHandler().getNickname() != null ?
                    consultation.getHandler().getNickname() : consultation.getHandler().getUsername());
        }

        return dto;
    }
}