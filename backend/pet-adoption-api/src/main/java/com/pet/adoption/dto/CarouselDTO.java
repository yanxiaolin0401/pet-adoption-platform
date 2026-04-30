package com.pet.adoption.dto;

import com.pet.adoption.entity.Carousel.CarouselStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CarouselDTO {
    private Long id;
    private String title;
    private String imageUrl;
    private String linkUrl;
    private Integer sortOrder;
    private CarouselStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}