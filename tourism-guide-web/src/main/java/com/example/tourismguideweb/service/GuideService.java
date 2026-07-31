package com.example.tourismguideweb.service;

import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.dto.GuideQueryDTO;
import com.example.tourismguideweb.entity.Guide;

import java.util.List;
import java.util.Map;

public interface GuideService {

    PageResult<Guide> queryPage(GuideQueryDTO query);

    Map<String, Object> getDetail(Long id, Long userId);

    void save(Guide guide);

    void update(Guide guide);

    void delete(Long id, Long userId);

    boolean like(Long guideId, Long userId);

    boolean collect(Long guideId, Long userId);

    List<Map<String, Object>> getComments(Long guideId);

    void addComment(Long guideId, Long userId, String content);
}
