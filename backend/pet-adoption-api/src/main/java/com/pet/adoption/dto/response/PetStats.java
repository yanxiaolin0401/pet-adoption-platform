package com.pet.adoption.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 宠物统计数据DTO
 *
 * @author sunhui
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetStats {

    /**
     * 总宠物数量
     */
    private Long totalPets;

    /**
     * 待领养数量
     */
    private Long availablePets;

    /**
     * 已领养数量
     */
    private Long adoptedPets;

    /**
     * 审核中数量
     */
    private Long pendingPets;

    /**
     * 猫的数量
     */
    private Long catCount;

    /**
     * 狗的数量
     */
    private Long dogCount;

    /**
     * 其他数量
     */
    private Long otherCount;

    /**
     * 用户总数
     */
    private Long totalUsers;
}
