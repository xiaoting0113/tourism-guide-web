package com.example.tourismguideweb.controller;

import cn.hutool.core.util.IdUtil;
import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.util.QiniuUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@Api(tags = "文件上传接口")
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final QiniuUtil qiniuUtil;

    @Value("${file.upload.path}")
    private String uploadPath;

    @ApiOperation("上传文件")
    @PostMapping("/file")
    public Result<?> upload(@RequestParam("file") MultipartFile file) {
        try {
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileName = IdUtil.fastSimpleUUID() + ext;

            // 先尝试七牛云上传
            String url = qiniuUtil.upload(file.getBytes(), fileName);
            if (url == null) {
                // 七牛云不可用，本地存储
                Path dir = Paths.get(uploadPath);
                if (!Files.exists(dir)) Files.createDirectories(dir);
                Path target = dir.resolve(fileName);
                file.transferTo(target.toFile());
                url = "/uploads/" + fileName;
            }

            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("fileName", originalName);
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
