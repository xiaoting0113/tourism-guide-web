package com.example.tourismguideweb.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 支付宝沙箱支付工具类（演示用Stub）
 * 真实集成需引入 alipay-sdk-java 依赖并配置密钥
 */
@Slf4j
@Component
public class AlipayUtil {

    @Value("${alipay.app-id}")
    private String appId;

    @Value("${alipay.gateway-url}")
    private String gatewayUrl;

    public String createPayPage(String orderNo, String subject, String totalAmount) {
        log.info("【模拟支付】订单号: {}, 金额: {}元, 商品: {}", orderNo, totalAmount, subject);

        return "<!DOCTYPE html><html lang=\"zh\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + "<title>模拟支付</title>"
                + "<style>"
                + "*{margin:0;padding:0;box-sizing:border-box}"
                + "body{font-family:'Microsoft YaHei',sans-serif;background:#f5f5f5;display:flex;justify-content:center;align-items:center;min-height:100vh}"
                + ".card{background:#fff;padding:48px;border-radius:8px;box-shadow:0 2px 12px rgba(0,0,0,.08);text-align:center;max-width:420px;width:100%}"
                + "h2{font-size:22px;margin-bottom:24px;color:#222}"
                + ".info{margin-bottom:20px;color:#555;font-size:14px;line-height:1.8}"
                + ".amount{font-size:28px;color:#222;font-weight:700;margin:16px 0}"
                + "button{padding:12px 48px;background:#222;color:#fff;border:none;border-radius:4px;font-size:16px;cursor:pointer;margin-top:16px}"
                + "button:hover{background:#444}"
                + ".note{color:#999;font-size:12px;margin-top:20px}"
                + "</style></head><body>"
                + "<div class=\"card\">"
                + "<h2>模拟支付</h2>"
                + "<div class=\"info\">"
                + "<p>订单号: " + orderNo + "</p>"
                + "<p>商品: " + subject + "</p>"
                + "</div>"
                + "<p class=\"amount\">¥ " + totalAmount + "</p>"
                + "<button onclick=\"confirmPay()\">确认支付</button>"
                + "<p class=\"note\">课堂演示环境，不会产生真实交易</p>"
                + "</div>"
                + "<script>"
                + "function confirmPay(){"
                + "  if(window.opener){"
                + "    window.opener.postMessage({type:'PAY_SUCCESS',orderNo:'" + orderNo + "'},'*');"
                + "  }"
                + "  window.close();"
                + "}"
                + "</script></body></html>";
    }
}
