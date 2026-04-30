package com.pet.adoption.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传配置类
 * 提供文件上传相关工具方法
 *
 * @author sunhui
 * @since 1.0.0
 */
@Configuration
public class FileConfig {

    /**
     * 允许的图片格式
     */
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/gif",
            "image/webp"
    );

    /**
     * 允许的文档格式（用于身份证等）
     */
    private static final List<String> ALLOWED_DOCUMENT_TYPES = Arrays.asList(
            "image/jpeg",
            "image/jpg",
            "image/png"
    );

    @Value("${file.upload-path}")
    private String uploadPath;

    @Value("${file.access-path}")
    private String accessPath;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    /**
     * 上传图片文件
     *
     * @param file 上传的文件
     * @return 文件访问URL
     */
    public String uploadImage(MultipartFile file) throws IOException {
        return uploadFile(file, ALLOWED_IMAGE_TYPES, "image");
    }

    /**
     * 上传文档文件（身份证等）
     *
     * @param file 上传的文件
     * @return 文件访问URL
     */
    public String uploadDocument(MultipartFile file) throws IOException {
        return uploadFile(file, ALLOWED_DOCUMENT_TYPES, "document");
    }

    /**
     * 通用文件上传方法
     *
     * @param file        上传的文件
     * @param allowedTypes 允许的文件类型列表
     * @param category    文件分类（image/document）
     * @return 文件访问URL
     */
    private String uploadFile(MultipartFile file, List<String> allowedTypes, String category) throws IOException {
        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (!allowedTypes.contains(contentType)) {
            throw new IllegalArgumentException("不支持的文件类型: " + contentType);
        }

        // 创建上传目录
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        Path baseUploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
        Path uploadDir = baseUploadDir.resolve(category).resolve(datePath).normalize();
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = ".bin";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + extension;

        // 保存文件
        Path filePath = uploadDir.resolve(newFilename);
        file.transferTo(filePath);

        // 返回访问URL（包含context-path）
        String urlPrefix = contextPath != null && !contextPath.isEmpty() ? contextPath : "";
        return urlPrefix + accessPath + "/" + category + "/" + datePath + "/" + newFilename;
    }

    /**
     * 删除文件
     *
     * @param fileUrl 文件URL
     */
    public void deleteFile(String fileUrl) {
        try {
            if (fileUrl == null || fileUrl.isBlank()) {
                return;
            }

            // 构建完整的access path（包含context-path）
            String urlPrefix = contextPath != null && !contextPath.isEmpty() ? contextPath : "";
            String fullAccessPath = urlPrefix + accessPath;

            if (!fileUrl.startsWith(fullAccessPath)) {
                return;
            }

            // 从URL提取文件路径
            String relativePath = fileUrl.substring(fullAccessPath.length());
            if (relativePath.startsWith("/")) {
                relativePath = relativePath.substring(1);
            }

            Path baseUploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
            Path filePath = baseUploadDir.resolve(relativePath).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // 删除失败不抛异常，仅记录日志
            System.err.println("删除文件失败: " + fileUrl + ", " + e.getMessage());
        }
    }
}
