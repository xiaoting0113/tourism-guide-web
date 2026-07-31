package com.example.tourismguideweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tourismguideweb.common.BusinessException;
import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.entity.*;
import com.example.tourismguideweb.mapper.*;
import com.example.tourismguideweb.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserMapper userMapper;
    private final GuideMapper guideMapper;
    private final GuideBookingMapper guideBookingMapper;
    private final ProductOrderMapper productOrderMapper;
    private final DestinationMapper destinationMapper;
    private final ProductMapper productMapper;

    @Override
    public PageResult<User> getUserList(Integer page, Integer size, String keyword, Integer status, String roleType) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword));
        }
        if (status != null) wrapper.eq(User::getStatus, status);
        if (StringUtils.hasText(roleType)) wrapper.eq(User::getRoleType, roleType);
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> p = new Page<>(page, size);
        Page<User> result = userMapper.selectPage(p, wrapper);
        return PageResult.of(result);
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException(404, "用户不存在");
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public void auditMerchant(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null || !"MERCHANT".equals(user.getRoleType())) {
            throw new BusinessException(400, "用户不是商家");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public PageResult<Guide> getGuideList(Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<Guide> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Guide::getStatus, status);
        wrapper.orderByDesc(Guide::getCreateTime);
        Page<Guide> p = new Page<>(page, size);
        Page<Guide> result = guideMapper.selectPage(p, wrapper);
        return PageResult.of(result);
    }

    @Override
    public void auditGuide(Long guideId, Integer status) {
        Guide guide = guideMapper.selectById(guideId);
        if (guide == null) throw new BusinessException(404, "攻略不存在");
        guide.setStatus(status);
        guideMapper.updateById(guide);
    }

    @Override
    public PageResult<GuideBooking> getBookingList(Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<GuideBooking> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(GuideBooking::getStatus, status);
        wrapper.orderByDesc(GuideBooking::getCreateTime);
        Page<GuideBooking> p = new Page<>(page, size);
        Page<GuideBooking> result = guideBookingMapper.selectPage(p, wrapper);
        return PageResult.of(result);
    }

    @Override
    public PageResult<ProductOrder> getOrderList(Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<ProductOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(ProductOrder::getStatus, status);
        wrapper.orderByDesc(ProductOrder::getCreateTime);
        Page<ProductOrder> p = new Page<>(page, size);
        Page<ProductOrder> result = productOrderMapper.selectPage(p, wrapper);
        return PageResult.of(result);
    }

    @Override
    public void deleteDestination(Long id) {
        destinationMapper.deleteById(id);
    }

    @Override
    public void saveDestination(Destination destination) {
        if (destination.getId() != null) {
            destinationMapper.updateById(destination);
        } else {
            destination.setStatus(1);
            destinationMapper.insert(destination);
        }
    }

    @Override
    public Map<String, Object> getDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.selectCount(null));
        data.put("guideCount", guideMapper.selectCount(null));
        data.put("destinationCount", destinationMapper.selectCount(null));
        data.put("bookingCount", guideBookingMapper.selectCount(null));
        data.put("orderCount", productOrderMapper.selectCount(null));
        data.put("productCount", productMapper.selectCount(null));
        data.put("pendingAuditUser", userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStatus, 0)));
        data.put("pendingAuditGuide", guideMapper.selectCount(
                new LambdaQueryWrapper<Guide>().eq(Guide::getStatus, 2)));
        return data;
    }
}
