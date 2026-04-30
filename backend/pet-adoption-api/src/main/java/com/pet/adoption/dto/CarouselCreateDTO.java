package com.pet.adoption.dto;

import com.pet.adoption.entity.Carousel.CarouselStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CarouselCreateDTO {
    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "图片URL不能为空")
    private String imageUrl;

    private String linkUrl;

    private Integer sortOrder = 0;

    private CarouselStatus status = CarouselStatus.ACTIVE;
}