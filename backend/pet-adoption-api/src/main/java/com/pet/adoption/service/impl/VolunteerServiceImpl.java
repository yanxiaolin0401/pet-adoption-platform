package com.pet.adoption.service.impl;

import com.pet.adoption.dto.VolunteerRegistrationDTO;
import com.pet.adoption.entity.Article;
import com.pet.adoption.entity.VolunteerRegistration;
import com.pet.adoption.entity.VolunteerRegistration.RegistrationStatus;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.ArticleRepository;
import com.pet.adoption.repository.VolunteerRegistrationRepository;
import com.pet.adoption.service.VolunteerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VolunteerServiceImpl implements VolunteerService {

    private final VolunteerRegistrationRepository registrationRepository;
    private final ArticleRepository articleRepository;

    @Override
    @Transactional
    public VolunteerRegistrationDTO register(Long userId, VolunteerRegistrationDTO.RegisterRequest request) {
        // 检查文章是否存在且为志愿活动类型
        Article article = articleRepository.findByIdWithAuthor(request.getArticleId())
                .orElseThrow(() -> BusinessException.notFound("活动不存在"));

        if (article.getArticleType() != Article.ArticleType.VOLUNTEER) {
            throw BusinessException.badRequest("该文章不是志愿活动");
        }

        if (article.getStatus() != Article.ArticleStatus.PUBLISHED) {
            throw BusinessException.badRequest("该活动未发布");
        }

        // 检查是否已报名
        if (registrationRepository.existsByArticleIdAndUserId(request.getArticleId(), userId)) {
            throw BusinessException.badRequest("您已报名该活动");
        }

        VolunteerRegistration registration = new VolunteerRegistration();
        registration.setArticleId(request.getArticleId());
        registration.setUserId(userId);
        registration.setContactPhone(request.getContactPhone());
        registration.setRemark(request.getRemark());
        registration.setStatus(RegistrationStatus.PENDING);

        VolunteerRegistration saved = registrationRepository.save(registration);
        return toDTO(saved, article.getTitle());
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long articleId) {
        VolunteerRegistration registration = registrationRepository.findByArticleIdAndUserId(articleId, userId)
                .orElseThrow(() -> BusinessException.notFound("报名记录不存在"));

        registration.setStatus(RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);
    }

    @Override
    public boolean isRegistered(Long articleId, Long userId) {
        return registrationRepository.existsByArticleIdAndUserId(articleId, userId);
    }

    @Override
    public List<VolunteerRegistrationDTO> getMyRegistrations(Long userId) {
        return registrationRepository.findByUserId(userId).stream()
                .map(r -> {
                    Article article = articleRepository.findById(r.getArticleId()).orElse(null);
                    return toDTO(r, article != null ? article.getTitle() : null);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<VolunteerRegistrationDTO> getRegistrations(Long articleId) {
        return registrationRepository.findByArticleId(articleId).stream()
                .map(r -> toDTO(r, null))
                .collect(Collectors.toList());
    }

    @Override
    public long countRegistrations(Long articleId) {
        return registrationRepository.countByArticleIdAndStatus(articleId, RegistrationStatus.PENDING) +
               registrationRepository.countByArticleIdAndStatus(articleId, RegistrationStatus.CONFIRMED);
    }

    private VolunteerRegistrationDTO toDTO(VolunteerRegistration registration, String articleTitle) {
        VolunteerRegistrationDTO dto = new VolunteerRegistrationDTO();
        dto.setId(registration.getId());
        dto.setArticleId(registration.getArticleId());
        dto.setArticleTitle(articleTitle);
        dto.setUserId(registration.getUserId());
        dto.setContactPhone(registration.getContactPhone());
        dto.setRemark(registration.getRemark());
        dto.setStatus(registration.getStatus().name());
        dto.setCreatedAt(registration.getCreatedAt());

        if (registration.getUser() != null) {
            dto.setUserName(registration.getUser().getNickname() != null ?
                    registration.getUser().getNickname() : registration.getUser().getUsername());
            dto.setUserPhone(registration.getUser().getPhone());
        }

        return dto;
    }
}