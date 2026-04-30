package com.pet.adoption.controller;

import com.pet.adoption.dto.CarouselCreateDTO;
import com.pet.adoption.dto.CarouselDTO;
import com.pet.adoption.service.CarouselService;
import com.pet.adoption.util.Result;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图控制器
 * 提供轮播图列表、管理等接口
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class CarouselController {

    private final CarouselService carouselService;

    /**
     * 获取启用的轮播图列表
     *
     * @return 轮播图列表
     */
    @GetMapping("/carousels")
    public Result<List<CarouselDTO>> getActiveList() {
        List<CarouselDTO> result = carouselService.getActiveList();
        return Result.success(result);
    }

    /**
     * 管理员轮播图控制器
     */
    @RestController
    @RequestMapping("/admin/carousels")
    @RequiredArgsConstructor
    static class AdminCarouselController {

        private final CarouselService carouselService;

        /**
         * 获取所有轮播图列表（管理员）
         *
         * @return 轮播图列表
         */
        @GetMapping
        public Result<List<CarouselDTO>> getAllList() {
            List<CarouselDTO> result = carouselService.getAllList();
            return Result.success(result);
        }

        /**
         * 获取轮播图详情
         *
         * @param id 轮播图ID
         * @return 轮播图详情
         */
        @GetMapping("/{id}")
        public Result<CarouselDTO> getById(@PathVariable Long id) {
            CarouselDTO result = carouselService.getById(id);
            return Result.success(result);
        }

        /**
         * 创建轮播图
         *
         * @param dto 轮播图创建请求
         * @return 创建的轮播图
         */
        @PostMapping
        public Result<CarouselDTO> create(@Valid @RequestBody CarouselCreateDTO dto) {
            CarouselDTO result = carouselService.create(dto);
            return Result.success(result);
        }

        /**
         * 更新轮播图
         *
         * @param id  轮播图ID
         * @param dto 更新请求
         * @return 更新后的轮播图
         */
        @PutMapping("/{id}")
        public Result<CarouselDTO> update(@PathVariable Long id, @Valid @RequestBody CarouselCreateDTO dto) {
            CarouselDTO result = carouselService.update(id, dto);
            return Result.success(result);
        }

        /**
         * 删除轮播图
         *
         * @param id 轮播图ID
         */
        @DeleteMapping("/{id}")
        public Result<Void> delete(@PathVariable Long id) {
            carouselService.delete(id);
            return Result.success(null);
        }

        /**
         * 切换轮播图状态（启用/禁用）
         *
         * @param id 轮播图ID
         * @return 更新后的轮播图
         */
        @PostMapping("/{id}/toggle")
        public Result<CarouselDTO> toggleStatus(@PathVariable Long id) {
            CarouselDTO result = carouselService.toggleStatus(id);
            return Result.success(result);
        }
    }
}