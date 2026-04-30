package com.pet.adoption.service;

import com.pet.adoption.dto.request.PetCreateRequest;
import com.pet.adoption.dto.request.PetUpdateRequest;
import com.pet.adoption.dto.response.PetDetailResponse;
import com.pet.adoption.dto.response.PetListResponse;
import com.pet.adoption.dto.response.PetStats;
import com.pet.adoption.entity.Pet;
import com.pet.adoption.entity.Pet.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 宠物服务接口
 *
 * @author sunhui
 * @since 1.0.0
 */
public interface PetService {

    /**
     * 获取宠物列表（分页、筛选）
     *
     * @param species        物种（可选）
     * @param healthStatus   健康状况（可选）
     * @param adoptionStatus 领养状态（可选）
     * @param keyword        搜索关键词（可选）
     * @param pageable       分页参数
     * @return 宠物列表
     */
    Page<PetListResponse> getPetList(Species species, HealthStatus healthStatus,
                                     AdoptionStatus adoptionStatus, Gender gender,
                                     String breed, Integer minAge, Integer maxAge,
                                     String keyword, Pageable pageable);

    /**
     * 获取宠物详情
     *
     * @param petId 宠物ID
     * @param userId 用户ID（可选，用于检查收藏状态）
     * @return 宠物详情
     */
    PetDetailResponse getPetDetail(Long petId, Long userId);

    /**
     * 增加宠物浏览量
     *
     * @param petId 宠物ID
     */
    void incrementViewCount(Long petId);

    /**
     * 创建宠物（管理员）
     *
     * @param request 创建请求
     * @param images  图片列表
     * @return 创建的宠物信息
     */
    Pet createPet(PetCreateRequest request, List<MultipartFile> images) throws Exception;

    /**
     * 从JSON创建宠物（前端上传图片后调用）
     *
     * @param request 创建请求（包含图片URL）
     * @return 创建的宠物信息
     */
    Pet createPetFromJson(PetCreateRequest request);

    /**
     * 更新宠物（管理员）
     *
     * @param petId   宠物ID
     * @param request 更新请求
     * @param images  新图片列表（可选）
     * @return 更新后的宠物信息
     */
    Pet updatePet(Long petId, PetUpdateRequest request, List<MultipartFile> images) throws Exception;

    /**
     * 删除宠物（管理员）
     *
     * @param petId 宠物ID
     */
    void deletePet(Long petId);

    /**
     * 切换收藏状态
     *
     * @param userId 用户ID
     * @param petId  宠物ID
     * @return true-收藏 false-取消收藏
     */
    boolean toggleFavorite(Long userId, Long petId);

    /**
     * 检查用户是否已收藏
     *
     * @param userId 用户ID
     * @param petId  宠物ID
     * @return true-已收藏 false-未收藏
     */
    boolean isFavorited(Long userId, Long petId);

    /**
     * 获取用户的收藏列表
     *
     * @param userId   用户ID
     * @param pageable 分页参数
     * @return 收藏的宠物列表
     */
    Page<PetListResponse> getFavoritePets(Long userId, Pageable pageable);

    /**
     * 获取统计数据
     *
     * @return 统计数据
     */
    PetStats getStats();
}
