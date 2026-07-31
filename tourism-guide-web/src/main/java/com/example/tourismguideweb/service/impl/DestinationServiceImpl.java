package com.example.tourismguideweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tourismguideweb.common.BusinessException;
import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.dto.DestinationQueryDTO;
import com.example.tourismguideweb.entity.AccommodationRecommend;
import com.example.tourismguideweb.entity.BrowseHistory;
import com.example.tourismguideweb.entity.Destination;
import com.example.tourismguideweb.entity.DestinationCategory;
import com.example.tourismguideweb.entity.FoodRecommend;
import com.example.tourismguideweb.mapper.AccommodationRecommendMapper;
import com.example.tourismguideweb.mapper.BrowseHistoryMapper;
import com.example.tourismguideweb.mapper.DestinationCategoryMapper;
import com.example.tourismguideweb.mapper.DestinationMapper;
import com.example.tourismguideweb.mapper.FoodRecommendMapper;
import com.example.tourismguideweb.service.DestinationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DestinationServiceImpl implements DestinationService {

    private final DestinationMapper destinationMapper;
    private final DestinationCategoryMapper categoryMapper;
    private final BrowseHistoryMapper browseHistoryMapper;
    private final FoodRecommendMapper foodRecommendMapper;
    private final AccommodationRecommendMapper accommodationRecommendMapper;

    @Override
    public PageResult<Destination> queryPage(DestinationQueryDTO query) {
        // 有关键词时使用相关度排序，否则使用默认查询
        if (StringUtils.hasText(query.getKeyword())) {
            Page<Destination> page = new Page<>(query.getPage(), query.getSize());
            Page<Destination> result = (Page<Destination>) destinationMapper.searchByKeyword(
                    page,
                    query.getKeyword(),
                    query.getProvince(),
                    query.getCity(),
                    query.getCategoryId(),
                    query.getThemeId(),
                    query.getSeasonId()
            );
            return PageResult.of(result);
        }

        LambdaQueryWrapper<Destination> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Destination::getStatus, 1);

        if (StringUtils.hasText(query.getProvince())) {
            wrapper.eq(Destination::getProvince, query.getProvince());
        }
        if (StringUtils.hasText(query.getCity())) {
            wrapper.eq(Destination::getCity, query.getCity());
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(Destination::getCategoryId, query.getCategoryId());
        }
        if (query.getThemeId() != null) {
            wrapper.like(Destination::getThemeIds, query.getThemeId() + ",");
        }
        if (query.getSeasonId() != null) {
            wrapper.like(Destination::getSeasonIds, query.getSeasonId() + ",");
        }
        wrapper.orderByDesc(Destination::getViewCount);

        Page<Destination> page = new Page<>(query.getPage(), query.getSize());
        Page<Destination> result = destinationMapper.selectPage(page, wrapper);
        return PageResult.of(result);
    }

    @Override
    public Map<String, Object> getDetail(Long id) {
        Destination dest = destinationMapper.selectById(id);
        if (dest == null) {
            throw new BusinessException(404, "景点不存在");
        }
        // 增加浏览量
        destinationMapper.update(null, new LambdaUpdateWrapper<Destination>()
                .eq(Destination::getId, id)
                .setSql("view_count = view_count + 1"));

        // 获取周边景点（同城市）前5个
        List<Destination> nearby = destinationMapper.selectList(new LambdaQueryWrapper<Destination>()
                .eq(Destination::getCity, dest.getCity())
                .ne(Destination::getId, id)
                .eq(Destination::getStatus, 1)
                .last("LIMIT 5"));

        // 获取当地美食推荐（表可能未创建，容错处理）
        List<FoodRecommend> foods = new java.util.ArrayList<>();
        try {
            foods = foodRecommendMapper.selectList(
                    new LambdaQueryWrapper<FoodRecommend>()
                            .eq(FoodRecommend::getDestinationId, id));
        } catch (Exception ignored) {}
        // 获取住宿推荐（表可能未创建，容错处理）
        List<AccommodationRecommend> accommodations = new java.util.ArrayList<>();
        try {
            accommodations = accommodationRecommendMapper.selectList(
                    new LambdaQueryWrapper<AccommodationRecommend>()
                            .eq(AccommodationRecommend::getDestinationId, id));
        } catch (Exception ignored) {}

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("destination", dest);
        result.put("nearby", nearby);
        result.put("foods", foods);
        result.put("accommodations", accommodations);
        return result;
    }

    @Override
    public List<Destination> getNearby(Long id, int limit) {
        Destination dest = destinationMapper.selectById(id);
        if (dest == null) return List.of();
        return destinationMapper.selectList(new LambdaQueryWrapper<Destination>()
                .eq(Destination::getCity, dest.getCity())
                .ne(Destination::getId, id)
                .eq(Destination::getStatus, 1)
                .last("LIMIT " + limit));
    }

    @Override
    public List<DestinationCategory> getCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<DestinationCategory>()
                .orderByAsc(DestinationCategory::getSortOrder));
    }

    @Override
    public List<Destination> recommendByBrowse(Long userId, int limit) {
        if (userId == null) {
            return destinationMapper.selectList(new LambdaQueryWrapper<Destination>()
                    .eq(Destination::getStatus, 1)
                    .orderByDesc(Destination::getViewCount)
                    .last("LIMIT " + limit));
        }
        List<Map<String, Object>> list = browseHistoryMapper.recommendByBrowseHistory(userId, limit);
        if (list.isEmpty()) {
            return destinationMapper.selectList(new LambdaQueryWrapper<Destination>()
                    .eq(Destination::getStatus, 1)
                    .orderByDesc(Destination::getViewCount)
                    .last("LIMIT " + limit));
        }
        return list.stream().map(m -> {
            Destination d = new Destination();
            d.setId((Long) m.get("id"));
            d.setName((String) m.get("name"));
            d.setDescription((String) m.get("description"));
            d.setCity((String) m.get("city"));
            d.setImageUrl((String) m.get("image_url"));
            d.setViewCount(m.get("view_count") != null ? (Integer) m.get("view_count") : 0);
            return d;
        }).toList();
    }

    @Override
    public void incrementView(Long id) {
        destinationMapper.update(null, new LambdaUpdateWrapper<Destination>()
                .eq(Destination::getId, id)
                .setSql("view_count = view_count + 1"));
    }
}
