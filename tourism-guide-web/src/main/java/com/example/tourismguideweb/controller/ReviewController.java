package com.example.tourismguideweb.controller;

import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.dto.ReviewDTO;
import com.example.tourismguideweb.service.ReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Api(tags = "评价接口")
@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @ApiOperation("获取评价列表")
    @GetMapping("/list")
    public Result<?> list(@RequestParam String targetType,
                           @RequestParam Long targetId,
                           @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(reviewService.getReviews(targetType, targetId, page, size));
    }

    @ApiOperation("发表评价")
    @PostMapping("/add")
    public Result<?> add(@Valid @RequestBody ReviewDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        reviewService.addReview(dto.getTargetType(), dto.getTargetId(),
                dto.getRating(), dto.getContent(), userId);
        return Result.success("评价成功");
    }

    @ApiOperation("修改评价")
    @PutMapping("/update/{reviewId}")
    public Result<?> update(@PathVariable Long reviewId,
                            @RequestParam Integer rating,
                            @RequestParam String content,
                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        reviewService.updateReview(reviewId, rating, content, userId);
        return Result.success("修改成功");
    }

    @ApiOperation("删除评价")
    @DeleteMapping("/delete/{reviewId}")
    public Result<?> delete(@PathVariable Long reviewId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        reviewService.deleteReview(reviewId, userId);
        return Result.success("删除成功");
    }

    @ApiOperation("获取平均评分")
    @GetMapping("/avg")
    public Result<?> avg(@RequestParam String targetType, @RequestParam Long targetId) {
        return Result.success(reviewService.getAvgRating(targetType, targetId));
    }
}
