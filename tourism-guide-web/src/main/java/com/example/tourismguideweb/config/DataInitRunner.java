package com.example.tourismguideweb.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.tourismguideweb.mapper.DestinationMapper;
import com.example.tourismguideweb.service.AmapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 应用启动时自动检测，如果景点表为空则从高德地图 API 拉取真实景点数据填充。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitRunner implements CommandLineRunner {

    private final AmapService amapService;
    private final DestinationMapper destinationMapper;

    private static final List<String> CITIES = List.of(
            "北京", "上海", "杭州", "成都", "西安", "南京", "重庆", "广州",
            "深圳", "厦门", "三亚", "张家界", "桂林", "丽江", "大理",
            "拉萨", "哈尔滨", "青岛", "大连", "昆明"
    );

    @Override
    public void run(String... args) {
        try {
            Long count = destinationMapper.selectCount(new LambdaQueryWrapper<>());
            if (count != null && count > 0) {
                log.info("【数据初始化】景点表已有 {} 条数据，跳过自动填充。调用 POST /api/admin/seed-destinations?clear=true 可强制重建。", count);
                return;
            }
            log.info("【数据初始化】景点表为空，自动从高德API填充...");
            amapService.seedDestinations(CITIES, false, 3);
        } catch (Exception e) {
            log.error("【数据初始化】失败: {}", e.getMessage(), e);
        }
    }
}
