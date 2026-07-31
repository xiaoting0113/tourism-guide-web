package com.example.tourismguideweb.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.dto.DestinationQueryDTO;
import com.example.tourismguideweb.entity.Destination;
import com.example.tourismguideweb.entity.DestinationCategory;

import java.util.List;
import java.util.Map;

public interface DestinationService {

    PageResult<Destination> queryPage(DestinationQueryDTO query);

    Map<String, Object> getDetail(Long id);

    List<Destination> getNearby(Long id, int limit);

    List<DestinationCategory> getCategories();

    List<Destination> recommendByBrowse(Long userId, int limit);

    void incrementView(Long id);
}
