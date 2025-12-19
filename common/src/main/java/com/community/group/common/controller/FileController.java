package com.community.group.common.controller;

import com.community.group.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件上传控制器
 * 提供图片上传和访问功能
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Tag(name = "文件管理", description = "文件上传和访问接口")
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${file.upload-path:/tmp/community-group/uploads}")
    private String uploadPath;

    @Value("${file.access-url:http://localhost:8080/uploads}")
    private String accessUrl;

    /**
     * 上传图片
     *
     * @param file 图片文件
     * @return 图片访问URL
     */
    @Operation(summary = "上传图片", description = "上传图片文件，返回访问URL")
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("请选择要上传的文件");
        }

        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return Result.fail("文件名不能为空");
        }
        
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!isAllowedImageType(suffix)) {
            return Result.fail("只支持jpg、jpeg、png、gif、webp格式的图片");
        }

        // 生成文件存储路径：按日期分目录
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
        String relativePath = datePath + "/" + fileName;
        
        try {
            // 创建目录
            Path dirPath = Paths.get(uploadPath, datePath);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            
            // 保存文件
            Path filePath = Paths.get(uploadPath, relativePath);
            file.transferTo(filePath.toFile());
            
            // 返回访问URL
            String fileUrl = accessUrl + "/" + relativePath;
            log.info("文件上传成功: {}", fileUrl);
            
            return Result.success(fileUrl, "上传成功");
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.fail("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 批量上传图片
     *
     * @param files 图片文件数组
     * @return 图片访问URL列表
     */
    @Operation(summary = "批量上传图片", description = "批量上传图片文件，返回访问URL列表")
    @PostMapping("/upload/batch")
    public Result<String[]> uploadBatch(@RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length == 0) {
            return Result.fail("请选择要上传的文件");
        }

        String[] urls = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            Result<String> result = upload(files[i]);
            if (result.getCode() != 200) {
                return Result.fail("第" + (i + 1) + "个文件上传失败：" + result.getMessage());
            }
            urls[i] = result.getData();
        }

        return Result.success(urls, "上传成功");
    }

    /**
     * 检查是否为允许的图片类型
     */
    private boolean isAllowedImageType(String suffix) {
        return ".jpg".equals(suffix) || ".jpeg".equals(suffix) 
                || ".png".equals(suffix) || ".gif".equals(suffix) 
                || ".webp".equals(suffix);
    }
}
