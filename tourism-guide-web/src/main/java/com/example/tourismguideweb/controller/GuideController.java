package com.example.tourismguideweb.controller;

import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.dto.GuideQueryDTO;
import com.example.tourismguideweb.entity.Guide;
import com.example.tourismguideweb.service.GuideService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Api(tags = "攻略接口")
@RestController
@RequestMapping("/api/guide")
@RequiredArgsConstructor
public class GuideController {

    private final GuideService guideService;

    @ApiOperation("攻略分页搜索")
    @GetMapping("/list")
    public Result<?> list(GuideQueryDTO query) {
        return Result.success(guideService.queryPage(query));
    }

    @ApiOperation("攻略详情")
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(guideService.getDetail(id, userId));
    }

    @ApiOperation("发布攻略")
    @PostMapping("/save")
    public Result<?> save(@Valid @RequestBody Guide guide, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        guide.setUserId(userId);
        guide.setStatus(1);
        guideService.save(guide);
        return Result.success("发布成功");
    }

    @ApiOperation("更新攻略")
    @PutMapping("/update")
    public Result<?> update(@Valid @RequestBody Guide guide, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        guide.setUserId(userId);
        guideService.update(guide);
        return Result.success("更新成功");
    }

    @ApiOperation("删除攻略")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        guideService.delete(id, userId);
        return Result.success("删除成功");
    }

    @ApiOperation("点赞/取消点赞")
    @PostMapping("/like/{id}")
    public Result<?> like(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean liked = guideService.like(id, userId);
        return Result.success(liked ? "已点赞" : "已取消点赞");
    }

    @ApiOperation("收藏/取消收藏")
    @PostMapping("/collect/{id}")
    public Result<?> collect(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean collected = guideService.collect(id, userId);
        return Result.success(collected ? "已收藏" : "已取消收藏");
    }

    @ApiOperation("获取评论")
    @GetMapping("/comments/{guideId}")
    public Result<?> comments(@PathVariable Long guideId) {
        return Result.success(guideService.getComments(guideId));
    }

    @ApiOperation("发表评论")
    @PostMapping("/comment/{guideId}")
    public Result<?> comment(@PathVariable Long guideId, @RequestParam String content,
                              HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        guideService.addComment(guideId, userId, content);
        return Result.success("评论成功");
    }
}
