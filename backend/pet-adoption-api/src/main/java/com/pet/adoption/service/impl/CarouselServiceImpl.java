package com.pet.adoption.service.impl;

import com.pet.adoption.dto.CarouselCreateDTO;
import com.pet.adoption.dto.CarouselDTO;
import com.pet.adoption.entity.Carousel;
import com.pet.adoption.entity.Carousel.CarouselStatus;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.CarouselRepository;
import com.pet.adoption.service.CarouselService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarouselServiceImpl implements CarouselService {

    private final CarouselRepository carouselRepository;

    @Override
    public List<CarouselDTO> getActiveList() {
        return carouselRepository.findByStatusOrderBySortOrderAsc(CarouselStatus.ACTIVE).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CarouselDTO> getAllList() {
        return carouselRepository.findAllOrderBySortOrder().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CarouselDTO getById(Long id) {
        Carousel carousel = carouselRepository.findById(id)
                .orElseThrow(() -> new BusinessException("轮播图不存在"));
        return toDTO(carousel);
    }

    @Override
    @Transactional
    public CarouselDTO create(CarouselCreateDTO dto) {
        Carousel carousel = new Carousel();
        carousel.setTitle(dto.getTitle());
        carousel.setImageUrl(dto.getImageUrl());
        carousel.setLinkUrl(dto.getLinkUrl());
        carousel.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        carousel.setStatus(dto.getStatus() != null ? dto.getStatus() : CarouselStatus.ACTIVE);

        Carousel saved = carouselRepository.save(carousel);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public CarouselDTO update(Long id, CarouselCreateDTO dto) {
        Carousel carousel = carouselRepository.findById(id)
                .orElseThrow(() -> new BusinessException("轮播图不存在"));

        carousel.setTitle(dto.getTitle());
        carousel.setImageUrl(dto.getImageUrl());
        carousel.setLinkUrl(dto.getLinkUrl());
        if (dto.getSortOrder() != null) {
            carousel.setSortOrder(dto.getSortOrder());
        }
        if (dto.getStatus() != null) {
            carousel.setStatus(dto.getStatus());
        }

        Carousel saved = carouselRepository.save(carousel);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!carouselRepository.existsById(id)) {
            throw new BusinessException("轮播图不存在");
        }
        carouselRepository.deleteById(id);
    }

    @Override
    @Transactional
    public CarouselDTO toggleStatus(Long id) {
        Carousel carousel = carouselRepository.findById(id)
                .orElseThrow(() -> new BusinessException("轮播图不存在"));

        carousel.setStatus(carousel.getStatus() == CarouselStatus.ACTIVE ?
                CarouselStatus.INACTIVE : CarouselStatus.ACTIVE);

        Carousel saved = carouselRepository.save(carousel);
        return toDTO(saved);
    }

    private CarouselDTO toDTO(Carousel carousel) {
        CarouselDTO dto = new CarouselDTO();
        dto.setId(carousel.getId());
        dto.setTitle(carousel.getTitle());
        dto.setImageUrl(carousel.getImageUrl());
        dto.setLinkUrl(carousel.getLinkUrl());
        dto.setSortOrder(carousel.getSortOrder());
        dto.setStatus(carousel.getStatus());
        dto.setCreatedAt(carousel.getCreatedAt());
        dto.setUpdatedAt(carousel.getUpdatedAt());
        return dto;
    }
}