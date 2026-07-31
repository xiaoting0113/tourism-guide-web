package com.example.tourismguideweb.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 内容安全工具类（演示用Stub）
 * 真实集成需引入腾讯云SDK并配置密钥
 */
@Slf4j
@Component
public class ContentSecurityUtil {

    @Value("${tencent.cloud.secret-id}")
    private String secretId;

    public boolean checkText(String content) {
        log.info("【模拟审核】文本内容审核通过 (长度: {})", content != null ? content.length() : 0);
        return true;
    }
}
