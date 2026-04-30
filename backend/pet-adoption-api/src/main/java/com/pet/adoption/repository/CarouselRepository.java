package com.pet.adoption.repository;

import com.pet.adoption.entity.Carousel;
import com.pet.adoption.entity.Carousel.CarouselStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarouselRepository extends JpaRepository<Carousel, Long> {

    List<Carousel> findByStatusOrderBySortOrderAsc(CarouselStatus status);

    @Query("SELECT c FROM Carousel c ORDER BY c.sortOrder ASC")
    List<Carousel> findAllOrderBySortOrder();

    long countByStatus(CarouselStatus status);
}