package com.pet.adoption.service.impl;

import com.pet.adoption.dto.ComplaintCreateDTO;
import com.pet.adoption.dto.ComplaintDTO;
import com.pet.adoption.dto.ReplyDTO;
import com.pet.adoption.entity.Complaint;
import com.pet.adoption.entity.Complaint.ComplaintStatus;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.ComplaintRepository;
import com.pet.adoption.service.ComplaintService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;

    @Override
    public ComplaintDTO getById(Long id) {
        Complaint complaint = complaintRepository.findByIdWithUser(id)
                .orElseThrow(() -> new BusinessException("投诉不存在"));
        return toDTO(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintDTO> getByUserId(Long userId) {
        return complaintRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintDTO> getPendingList(Pageable pageable) {
        return complaintRepository.findByStatus(ComplaintStatus.PENDING, pageable)
                .map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintDTO> getAllList(Pageable pageable) {
        return complaintRepository.findAllWithUser(pageable)
                .map(this::toDTO);
    }

    @Override
    @Transactional
    public ComplaintDTO create(Long userId, ComplaintCreateDTO dto) {
        Complaint complaint = new Complaint();
        complaint.setUserId(userId);
        complaint.setComplaintType(dto.getComplaintType());
        complaint.setContent(dto.getContent());
        complaint.setStatus(ComplaintStatus.PENDING);

        Complaint saved = complaintRepository.save(complaint);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public ComplaintDTO reply(Long id, Long handlerId, ReplyDTO dto) {
        Complaint complaint = complaintRepository.findByIdWithUser(id)
                .orElseThrow(() -> new BusinessException("投诉不存在"));

        complaint.setHandlerId(handlerId);
        complaint.setReplyContent(dto.getReplyContent());
        complaint.setStatus(ComplaintStatus.REPLIED);

        Complaint saved = complaintRepository.save(complaint);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public void close(Long id) {
        Complaint complaint = complaintRepository.findByIdWithUser(id)
                .orElseThrow(() -> new BusinessException("投诉不存在"));
        complaint.setStatus(ComplaintStatus.CLOSED);
        complaintRepository.save(complaint);
    }

    private ComplaintDTO toDTO(Complaint complaint) {
        ComplaintDTO dto = new ComplaintDTO();
        dto.setId(complaint.getId());
        dto.setUserId(complaint.getUserId());
        dto.setComplaintType(complaint.getComplaintType());
        dto.setContent(complaint.getContent());
        dto.setStatus(complaint.getStatus());
        dto.setHandlerId(complaint.getHandlerId());
        dto.setReplyContent(complaint.getReplyContent());
        dto.setCreatedAt(complaint.getCreatedAt());
        dto.setUpdatedAt(complaint.getUpdatedAt());

        if (complaint.getUser() != null) {
            dto.setUserName(complaint.getUser().getNickname() != null ?
                    complaint.getUser().getNickname() : complaint.getUser().getUsername());
            dto.setUserPhone(complaint.getUser().getPhone());
        }

        if (complaint.getHandler() != null) {
            dto.setHandlerName(complaint.getHandler().getNickname() != null ?
                    complaint.getHandler().getNickname() : complaint.getHandler().getUsername());
        }

        return dto;
    }
}