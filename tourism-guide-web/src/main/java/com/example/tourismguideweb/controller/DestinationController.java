package com.example.tourismguideweb.controller;

import com.example.tourismguideweb.common.BusinessException;
import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.dto.DestinationQueryDTO;
import com.example.tourismguideweb.entity.BrowseHistory;
import com.example.tourismguideweb.mapper.BrowseHistoryMapper;
import com.example.tourismguideweb.service.DestinationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Api(tags = "景点接口")
@RestController
@RequestMapping("/api/destination")
@RequiredArgsConstructor
public class DestinationController {

    private final DestinationService destinationService;
    private final BrowseHistoryMapper browseHistoryMapper;

    @ApiOperation("景点分页搜索")
    @GetMapping("/list")
    public Result<?> list(DestinationQueryDTO query) {
        return Result.success(destinationService.queryPage(query));
    }

    @ApiOperation("景点详情")
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id, HttpServletRequest request) {
        // 记录浏览记录
        Long userId = (Long) request.getAttribute("userId");
        if (userId != null) {
            try {
                BrowseHistory bh = new BrowseHistory();
                bh.setUserId(userId);
                bh.setDestinationId(id);
                browseHistoryMapper.insert(bh);
            } catch (Exception ignored) {}
        }
        return Result.success(destinationService.getDetail(id));
    }

    @ApiOperation("景点分类列表")
    @GetMapping("/categories")
    public Result<?> categories() {
        return Result.success(destinationService.getCategories());
    }

    @ApiOperation("个性化推荐")
    @GetMapping("/recommend")
    public Result<?> recommend(HttpServletRequest request,
                                @RequestParam(defaultValue = "10") int limit) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(destinationService.recommendByBrowse(userId, limit));
    }

    @ApiOperation("周边景点")
    @GetMapping("/nearby/{id}")
    public Result<?> nearby(@PathVariable Long id, @RequestParam(defaultValue = "5") int limit) {
        return Result.success(destinationService.getNearby(id, limit));
    }
}
