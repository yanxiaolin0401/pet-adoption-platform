package com.pet.adoption.repository;

import com.pet.adoption.entity.PetImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 宠物图片Repository接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@Repository
public interface PetImageRepository extends JpaRepository<PetImage, Long> {

    /**
     * 根据宠物ID查找所有图片
     *
     * @param petId 宠物ID
     * @return 图片列表
     */
    List<PetImage> findByPetIdOrderBySortOrder(Long petId);

    /**
     * 查找宠物的封面图片
     *
     * @param petId 宠物ID
     * @return 封面图片或null
     */
    default PetImage findCoverByPetId(Long petId) {
        List<PetImage> images = findByPetIdOrderBySortOrder(petId);
        return images.isEmpty() ? null : images.get(0);
    }
}
