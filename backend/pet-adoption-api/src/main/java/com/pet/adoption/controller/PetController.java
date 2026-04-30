package com.pet.adoption.controller;

import com.pet.adoption.dto.request.PetCreateRequest;
import com.pet.adoption.dto.request.PetUpdateRequest;
import com.pet.adoption.dto.response.PetDetailResponse;
import com.pet.adoption.dto.response.PetListResponse;
import com.pet.adoption.dto.response.PetStats;
import com.pet.adoption.entity.Pet;
import com.pet.adoption.entity.Pet.AdoptionStatus;
import com.pet.adoption.entity.Pet.HealthStatus;
import com.pet.adoption.entity.Pet.Species;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.service.PetService;
import com.pet.adoption.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 宠物控制器
 * 提供宠物列表、详情、收藏等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping("/pets")
@Validated
public class PetController {

    @Autowired
    private PetService petService;

    /**
     * 获取宠物列表（支持多条件筛选）
     *
     * @param species       物种
     * @param healthStatus  健康状态
     * @param adoptionStatus 领养状态
     * @param gender        性别
     * @param breed         品种
     * @param minAge        最小月龄
     * @param maxAge        最大月龄
     * @param keyword       关键词
     * @param page          页码
     * @param size          每页数量
     * @return 宠物列表
     */
    @GetMapping
    public Result<Page<PetListResponse>> getPetList(
            @RequestParam(required = false) Species species,
            @RequestParam(required = false) HealthStatus healthStatus,
            @RequestParam(required = false) AdoptionStatus adoptionStatus,
            @RequestParam(required = false) Pet.Gender gender,
            @RequestParam(required = false) String breed,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "updatedAt"));

        Page<PetListResponse> result = petService.getPetList(
                species, healthStatus, adoptionStatus, gender, breed, minAge, maxAge, keyword, pageable);

        if (userId != null) {
            result.getContent().forEach(pet -> {
                pet.setIsFavorited(petService.isFavorited(userId, pet.getId()));
            });
        }

        return Result.success(result);
    }

    /**
     * 获取宠物详情
     *
     * @param id 宠物ID
     * @return 宠物详情
     */
    @GetMapping("/{id}")
    public Result<PetDetailResponse> getPetDetail(
            @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(petService.getPetDetail(id, userId));
    }

    /**
     * 增加宠物浏览量
     *
     * @param id 宠物ID
     */
    @PostMapping("/{id}/view")
    public Result<Void> incrementViewCount(@PathVariable("id") Long id) {
        petService.incrementViewCount(id);
        return Result.success();
    }

    /**
     * 收藏/取消收藏宠物
     *
     * @param petId 宠物ID
     * @return true-已收藏 false-已取消
     */
    @PostMapping("/{id}/fav")
    public Result<Boolean> toggleFavorite(
            @PathVariable("id") Long petId,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        boolean isFavorited = petService.toggleFavorite(userId, petId);
        return Result.success(isFavorited);
    }

    /**
     * 查询收藏状态
     *
     * @param petId 宠物ID
     * @return true-已收藏 false-未收藏
     */
    @GetMapping("/{id}/fav")
    public Result<Boolean> checkFavorite(
            @PathVariable("id") Long petId,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        boolean isFavorited = petService.isFavorited(userId, petId);
        return Result.success(isFavorited);
    }

    /**
     * 获取宠物统计数据
     *
     * @return 统计数据
     */
    @GetMapping("/stats")
    public Result<PetStats> getStats() {
        return Result.success(petService.getStats());
    }

    /**
     * 管理员宠物控制器
     * 提供宠物的增删改接口
     */
    @RestController
    @RequestMapping("/admin/pets")
    public static class AdminPetController {

        @Autowired
        private PetService petService;

        /**
         * 验证管理员权限
         */
        private void ensureAdmin(HttpServletRequest request) {
            Object role = request.getAttribute("userRole");
            if (!(role instanceof String roleStr) || !"ADMIN".equals(roleStr)) {
                throw BusinessException.forbidden("仅管理员可执行该操作");
            }
        }

        /**
         * 创建宠物（JSON方式）
         *
         * @param request 宠物创建请求
         */
        @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
        public Result<Void> createPetJson(
                @Valid @RequestBody PetCreateRequest request,
                HttpServletRequest httpRequest
        ) {
            ensureAdmin(httpRequest);
            petService.createPetFromJson(request);
            return Result.success("宠物创建成功");
        }

        /**
         * 创建宠物（文件上传方式）
         *
         * @param request 宠物创建请求
         * @param images  宠物图片列表
         */
        @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public Result<Void> createPetWithFiles(
                @Valid @RequestPart PetCreateRequest request,
                @RequestPart(value = "images", required = false) List<MultipartFile> images,
                HttpServletRequest httpRequest
        ) throws Exception {
            ensureAdmin(httpRequest);
            petService.createPet(request, images);
            return Result.success("宠物创建成功");
        }

        /**
         * 更新宠物信息（JSON方式）
         *
         * @param id      宠物ID
         * @param request 更新请求
         */
        @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
        public Result<Void> updatePetByJson(
                @PathVariable("id") Long id,
                @Valid @RequestBody PetUpdateRequest request,
                HttpServletRequest httpRequest
        ) throws Exception {
            ensureAdmin(httpRequest);
            petService.updatePet(id, request, null);
            return Result.success("宠物更新成功");
        }

        /**
         * 更新宠物信息（文件上传方式）
         *
         * @param id      宠物ID
         * @param request 更新请求
         * @param images  宠物图片列表
         */
        @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public Result<Void> updatePetWithFiles(
                @PathVariable("id") Long id,
                @Valid @RequestPart PetUpdateRequest request,
                @RequestPart(value = "images", required = false) List<MultipartFile> images,
                HttpServletRequest httpRequest
        ) throws Exception {
            ensureAdmin(httpRequest);
            petService.updatePet(id, request, images);
            return Result.success("宠物更新成功");
        }

        /**
         * 删除宠物
         *
         * @param id 宠物ID
         */
        @DeleteMapping("/{id}")
        public Result<Void> deletePet(@PathVariable("id") Long id, HttpServletRequest httpRequest) {
            ensureAdmin(httpRequest);
            petService.deletePet(id);
            return Result.success("宠物删除成功");
        }
    }
}
