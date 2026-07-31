package com.example.tourismguideweb.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 阿里云短信工具类（演示用Stub）
 * 真实集成需引入 dysmsapi20170525 依赖并配置密钥
 */
@Slf4j
@Component
public class SmsUtil {

    @Value("${aliyun.sms.sign-name}")
    private String signName;

    public boolean sendVerifyCode(String phone, String code) {
        log.info("【模拟短信】向 {} 发送验证码: {} (签名: {})", phone, code, signName);
        return true;
    }
}
