package com.pet.adoption.controller;

import com.pet.adoption.config.FileConfig;
import com.pet.adoption.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传控制器
 *
 * @author sunhui
 * @since 1.0.0
 */
@RestController
@RequestMapping("/upload")
public class FileUploadController {

    @Autowired
    private FileConfig fileConfig;

    /**
     * 上传图片
     *
     * @param file 上传的文件
     * @return 文件URL
     */
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file
    ) {
        try {
            // 检查文件大小
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.badRequest("只支持图片文件");
            }

            // 检查文件大小（超过10MB）
            if (file.getSize() > 10 * 1024 * 1024) {
                return Result.badRequest("图片大小不能超过10MB");
            }

            // 上传文件
            String imageUrl = fileConfig.uploadImage(file);

            Map<String, String> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("filename", file.getOriginalFilename());

            return Result.success("上传成功", result);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传文档（身份证等）
     *
     * @param file 上传的文件
     * @return 文件URL
     */
    @PostMapping("/document")
    public Result<Map<String, String>> uploadDocument(
            @RequestParam("file") MultipartFile file
    ) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 上传文件
            String fileUrl = fileConfig.uploadDocument(file);

            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", file.getOriginalFilename());

            return Result.success("上传成功", result);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
