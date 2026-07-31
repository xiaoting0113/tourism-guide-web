package com.example.tourismguideweb.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 七牛云存储工具类（演示用Stub）
 * 真实集成需引入 qiniu-java-sdk 依赖并配置密钥
 */
@Slf4j
@Component
public class QiniuUtil {

    @Value("${qiniu.access-key}")
    private String accessKey;

    public String upload(byte[] data, String fileName) {
        log.info("【模拟上传】文件名: {}, 大小: {} bytes", fileName, data != null ? data.length : 0);
        // 返回默认占位图URL
        return "https://via.placeholder.com/800x400?text=" + fileName;
    }
}
