package com.example.tourismguideweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tourismguideweb.common.BusinessException;
import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.entity.Review;
import com.example.tourismguideweb.entity.User;
import com.example.tourismguideweb.mapper.ReviewMapper;
import com.example.tourismguideweb.mapper.UserMapper;
import com.example.tourismguideweb.service.ReviewService;
import com.example.tourismguideweb.util.ContentSecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final UserMapper userMapper;
    private final ContentSecurityUtil contentSecurityUtil;

    @Override
    public PageResult<Review> getReviews(String targetType, Long targetId, Integer page, Integer size) {
        Page<Review> p = new Page<>(page, size);
        Page<Review> result = reviewMapper.selectPage(p,
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getTargetType, targetType)
                        .eq(Review::getTargetId, targetId)
                        .orderByDesc(Review::getCreateTime));
        return PageResult.of(result);
    }

    @Override
    public void addReview(String targetType, Long targetId, Integer rating, String content, Long userId) {
        contentSecurityUtil.checkText(content);
        Review review = new Review();
        review.setTargetType(targetType);
        review.setTargetId(targetId);
        review.setUserId(userId);
        review.setRating(rating);
        review.setContent(content);
        reviewMapper.insert(review);
    }

    @Override
    public void updateReview(Long reviewId, Integer rating, String content, Long userId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(404, "评价不存在");
        }
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能修改自己的评价");
        }
        contentSecurityUtil.checkText(content);
        review.setRating(rating);
        review.setContent(content);
        reviewMapper.updateById(review);
    }

    @Override
    public void deleteReview(Long reviewId, Long userId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(404, "评价不存在");
        }
        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && "ADMIN".equals(user.getRoleType());
        if (!review.getUserId().equals(userId) && !isAdmin) {
            throw new BusinessException(403, "只能删除自己的评价");
        }
        reviewMapper.deletePhysical(reviewId);
    }

    @Override
    public Double getAvgRating(String targetType, Long targetId) {
        return reviewMapper.selectAvgRating(targetType, targetId);
    }
}
