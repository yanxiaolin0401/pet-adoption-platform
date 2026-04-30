package com.pet.adoption.service;

import com.pet.adoption.dto.CarouselCreateDTO;
import com.pet.adoption.dto.CarouselDTO;

import java.util.List;

public interface CarouselService {

    List<CarouselDTO> getActiveList();

    List<CarouselDTO> getAllList();

    CarouselDTO getById(Long id);

    CarouselDTO create(CarouselCreateDTO dto);

    CarouselDTO update(Long id, CarouselCreateDTO dto);

    void delete(Long id);

    CarouselDTO toggleStatus(Long id);
}