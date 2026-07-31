package com.example.tourismguideweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tourismguideweb.common.BusinessException;
import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.dto.BookingDTO;
import com.example.tourismguideweb.entity.*;
import com.example.tourismguideweb.mapper.*;
import com.example.tourismguideweb.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final GuideServiceMapper guideServiceMapper;
    private final GuideBookingMapper guideBookingMapper;
    private final UserMapper userMapper;
    private final DestinationMapper destinationMapper;
    private final ReviewMapper reviewMapper;

    @Override
    public List<GuideService> getGuideServices(Long destinationId) {
        List<GuideService> services = guideServiceMapper.selectList(
                new LambdaQueryWrapper<GuideService>()
                        .eq(destinationId != null, GuideService::getDestinationId, destinationId)
                        .eq(GuideService::getStatus, 1)
                        .orderByDesc(GuideService::getCreateTime));
        enrichServiceInfo(services);
        return services;
    }

    @Override
    public List<Map<String, Object>> getGuides() {
        List<GuideService> services = guideServiceMapper.selectList(
                new LambdaQueryWrapper<GuideService>().eq(GuideService::getStatus, 1));
        if (services.isEmpty()) return List.of();

        Set<Long> userIds = new HashSet<>();
        for (GuideService s : services) userIds.add(s.getUserId());
        Map<Long, User> userMap = new HashMap<>();
        userMapper.selectBatchIds(userIds).forEach(u -> userMap.put(u.getId(), u));

        // 计算每个向导的综合评分
        Map<Long, Double> ratingMap = new HashMap<>();
        for (Long uid : userIds) {
            List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                    .eq(Review::getTargetType, "GUIDE")
                    .eq(Review::getTargetId, uid));
            double avg = reviews.isEmpty() ? 0 : reviews.stream().mapToInt(Review::getRating).average().orElse(0);
            ratingMap.put(uid, Math.round(avg * 10) / 10.0);
        }

        // 按向导聚合
        Map<Long, List<GuideService>> grouped = new LinkedHashMap<>();
        for (GuideService s : services) {
            grouped.computeIfAbsent(s.getUserId(), k -> new ArrayList<>()).add(s);
        }
        Set<Long> allDestIds = new HashSet<>();
        for (GuideService s : services) {
            if (s.getDestinationId() != null) allDestIds.add(s.getDestinationId());
        }
        Map<Long, Destination> destMap = new HashMap<>();
        destinationMapper.selectBatchIds(allDestIds).forEach(d -> destMap.put(d.getId(), d));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, List<GuideService>> entry : grouped.entrySet()) {
            Long uid = entry.getKey();
            List<GuideService> svcs = entry.getValue();
            User u = userMap.get(uid);
            if (u == null) continue;

            Set<String> langs = new LinkedHashSet<>();
            Set<String> areas = new LinkedHashSet<>();
            double minPrice = Double.MAX_VALUE;
            for (GuideService s : svcs) {
                if (s.getLanguages() != null) langs.addAll(Arrays.asList(s.getLanguages().split("[,，]")));
                if (s.getDestinationId() != null && destMap.containsKey(s.getDestinationId())) {
                    areas.add(destMap.get(s.getDestinationId()).getName());
                }
                if (s.getPrice() != null) {
                    minPrice = Math.min(minPrice, s.getPrice().doubleValue());
                }
            }

            Map<String, Object> guide = new LinkedHashMap<>();
            guide.put("userId", uid);
            guide.put("guideName", u.getNickname() != null ? u.getNickname() : u.getUsername());
            guide.put("guideAvatar", u.getAvatar());
            guide.put("languages", String.join("、", langs));
            guide.put("areas", String.join("、", areas));
            guide.put("avgRating", ratingMap.getOrDefault(uid, 0.0));
            guide.put("minPrice", minPrice == Double.MAX_VALUE ? 0 : minPrice);
            guide.put("serviceCount", svcs.size());
            result.add(guide);
        }
        return result;
    }

    @Override
    public List<GuideService> getServicesByGuide(Long guideUserId) {
        List<GuideService> services = guideServiceMapper.selectList(
                new LambdaQueryWrapper<GuideService>()
                        .eq(GuideService::getUserId, guideUserId)
                        .eq(GuideService::getStatus, 1));
        enrichServiceInfo(services);
        return services;
    }

    private void enrichServiceInfo(List<GuideService> services) {
        if (services.isEmpty()) return;
        Set<Long> userIds = new HashSet<>();
        Set<Long> destIds = new HashSet<>();
        for (GuideService s : services) {
            userIds.add(s.getUserId());
            if (s.getDestinationId() != null) destIds.add(s.getDestinationId());
        }
        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            userMapper.selectBatchIds(userIds).forEach(u -> userMap.put(u.getId(), u));
        }
        Map<Long, Destination> destMap = new HashMap<>();
        if (!destIds.isEmpty()) {
            destinationMapper.selectBatchIds(destIds).forEach(d -> destMap.put(d.getId(), d));
        }
        for (GuideService s : services) {
            User u = userMap.get(s.getUserId());
            if (u != null) {
                s.setGuideName(u.getNickname() != null ? u.getNickname() : u.getUsername());
                s.setGuideAvatar(u.getAvatar());
            }
            Destination d = destMap.get(s.getDestinationId());
            if (d != null) s.setDestinationName(d.getName());
        }
    }

    @Override
    @Transactional
    public GuideBooking createBooking(BookingDTO dto, Long touristId) {
        // 日期校验：不能预约过去
        if (dto.getBookingDate() == null || dto.getBookingDate().isBefore(LocalDate.now())) {
            throw new BusinessException(400, "预约日期不能早于今天");
        }
        // 人数校验
        if (dto.getPeopleCount() == null || dto.getPeopleCount() < 1) {
            throw new BusinessException(400, "出行人数至少为1人");
        }
        if (dto.getPeopleCount() > 3) {
            throw new BusinessException(400, "出行人数不能超过3人");
        }

        GuideService service = guideServiceMapper.selectById(dto.getServiceId());
        if (service == null || service.getStatus() != 1) {
            throw new BusinessException(400, "该向导服务暂不可用");
        }

        // 向导同一天只能有一个有效订单
        Long count = guideBookingMapper.selectCount(new LambdaQueryWrapper<GuideBooking>()
                .eq(GuideBooking::getServiceId, dto.getServiceId())
                .eq(GuideBooking::getBookingDate, dto.getBookingDate())
                .in(GuideBooking::getStatus, 0, 1, 2));
        if (count > 0) {
            throw new BusinessException(400, "该向导当天已被预约，请选择其他日期");
        }

        GuideBooking booking = new GuideBooking();
        booking.setServiceId(dto.getServiceId());
        booking.setTouristId(touristId);
        booking.setBookingDate(dto.getBookingDate());
        booking.setPeopleCount(dto.getPeopleCount());
        booking.setTotalPrice(service.getPrice().multiply(BigDecimal.valueOf(dto.getPeopleCount())));
        booking.setContactName(dto.getContactName());
        booking.setContactPhone(dto.getContactPhone());
        booking.setRemark(dto.getRemark());
        booking.setStatus(0);
        guideBookingMapper.insert(booking);

        return booking;
    }

    @Override
    public PageResult<GuideBooking> getMyBookings(Long touristId, Integer page, Integer size) {
        Page<GuideBooking> p = new Page<>(page, size);
        Page<GuideBooking> result = guideBookingMapper.selectPage(p,
                new LambdaQueryWrapper<GuideBooking>()
                        .eq(GuideBooking::getTouristId, touristId)
                        .orderByDesc(GuideBooking::getCreateTime));
        enrichBookings(result.getRecords());
        return PageResult.of(result);
    }

    @Override
    public PageResult<GuideBooking> getGuideBookings(Long guideId, Integer page, Integer size) {
        List<GuideService> services = guideServiceMapper.selectList(
                new LambdaQueryWrapper<GuideService>().eq(GuideService::getUserId, guideId));
        if (services.isEmpty()) return new PageResult<GuideBooking>(0L, (long)page, (long)size, java.util.Collections.emptyList());
        List<Long> serviceIds = services.stream().map(GuideService::getId).collect(Collectors.toList());

        Page<GuideBooking> p = new Page<>(page, size);
        Page<GuideBooking> result = guideBookingMapper.selectPage(p,
                new LambdaQueryWrapper<GuideBooking>()
                        .in(GuideBooking::getServiceId, serviceIds)
                        .orderByDesc(GuideBooking::getCreateTime));
        enrichBookings(result.getRecords());
        return PageResult.of(result);
    }

    private void enrichBookings(List<GuideBooking> bookings) {
        if (bookings.isEmpty()) return;
        Set<Long> serviceIds = new HashSet<>();
        Set<Long> touristIds = new HashSet<>();
        for (GuideBooking b : bookings) {
            serviceIds.add(b.getServiceId());
            touristIds.add(b.getTouristId());
        }
        Map<Long, GuideService> svcMap = new HashMap<>();
        guideServiceMapper.selectBatchIds(serviceIds).forEach(s -> svcMap.put(s.getId(), s));
        Map<Long, User> userMap = new HashMap<>();
        userMapper.selectBatchIds(touristIds).forEach(u -> userMap.put(u.getId(), u));

        for (GuideBooking b : bookings) {
            GuideService svc = svcMap.get(b.getServiceId());
            if (svc != null) b.setServiceId(svc.getId()); // ensure loaded
        }
    }

    @Override
    public Map<String, Object> getBookingDetail(Long bookingId) {
        GuideBooking booking = guideBookingMapper.selectById(bookingId);
        if (booking == null) throw new BusinessException(404, "订单不存在");
        GuideService svc = guideServiceMapper.selectById(booking.getServiceId());
        if (svc != null) {
            User guide = userMapper.selectById(svc.getUserId());
            if (guide != null) svc.setGuideName(guide.getNickname() != null ? guide.getNickname() : guide.getUsername());
            Destination dest = destinationMapper.selectById(svc.getDestinationId());
            if (dest != null) svc.setDestinationName(dest.getName());
        }
        User tourist = userMapper.selectById(booking.getTouristId());
        Map<String, Object> result = new HashMap<>();
        result.put("booking", booking);
        result.put("guideService", svc);
        result.put("tourist", tourist);
        return result;
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId, Long userId) {
        GuideBooking booking = guideBookingMapper.selectById(bookingId);
        if (booking == null) throw new BusinessException(404, "订单不存在");
        GuideService svc = guideServiceMapper.selectById(booking.getServiceId());

        boolean isTourist = booking.getTouristId().equals(userId);
        boolean isGuide = svc != null && svc.getUserId().equals(userId);
        if (!isTourist && !isGuide) throw new BusinessException(403, "无权操作此订单");

        // 游客只能在待确认(0)时取消，向导可在待确认(0)或已确认(1)时取消
        if (isTourist && booking.getStatus() != 0) throw new BusinessException(400, "当前状态不允许取消");
        if (isGuide && booking.getStatus() != 0 && booking.getStatus() != 1) throw new BusinessException(400, "当前状态不允许取消");
        booking.setStatus(3);
        guideBookingMapper.updateById(booking);
    }

    @Override
    @Transactional
    public void confirmBooking(Long bookingId, Long guideId) {
        GuideBooking booking = guideBookingMapper.selectById(bookingId);
        if (booking == null) throw new BusinessException(404, "订单不存在");
        GuideService svc = guideServiceMapper.selectById(booking.getServiceId());
        if (svc == null || !svc.getUserId().equals(guideId))
            throw new BusinessException(403, "只有该向导才能确认订单");
        if (booking.getStatus() != 0) throw new BusinessException(400, "当前状态不允许确认");
        booking.setStatus(1);
        guideBookingMapper.updateById(booking);
    }

    @Override
    @Transactional
    public void paySuccess(Long bookingId, String tradeNo) {
        GuideBooking booking = guideBookingMapper.selectById(bookingId);
        if (booking != null && booking.getStatus() == 1) {
            booking.setStatus(2);
            guideBookingMapper.updateById(booking);
        }
    }

    @Override
    @Transactional
    public void deleteBooking(Long bookingId, Long userId) {
        GuideBooking booking = guideBookingMapper.selectById(bookingId);
        if (booking == null) throw new BusinessException(404, "订单不存在");
        GuideService svc = guideServiceMapper.selectById(booking.getServiceId());

        boolean isTourist = booking.getTouristId().equals(userId);
        boolean isGuide = svc != null && svc.getUserId().equals(userId);
        if (!isTourist && !isGuide) throw new BusinessException(403, "无权操作");

        if (booking.getStatus() != 3) throw new BusinessException(400, "只能删除已取消的订单");
        guideBookingMapper.deleteById(bookingId);
    }

    @Override
    public List<Map<String, Object>> getGuideReviews(Long guideUserId) {
        List<GuideService> services = guideServiceMapper.selectList(
                new LambdaQueryWrapper<GuideService>().eq(GuideService::getUserId, guideUserId));
        if (services.isEmpty()) return List.of();

        List<Long> svcIds = services.stream().map(GuideService::getId).collect(Collectors.toList());

        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getTargetType, "GUIDE_SERVICE")
                .in(Review::getTargetId, svcIds)
                .orderByDesc(Review::getCreateTime));
        if (reviews.isEmpty()) return List.of();

        Set<Long> userIds = reviews.stream().map(Review::getUserId).collect(Collectors.toSet());
        Map<Long, User> userMap = new HashMap<>();
        userMapper.selectBatchIds(userIds).forEach(u -> userMap.put(u.getId(), u));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Review r : reviews) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", r.getId());
            item.put("rating", r.getRating());
            item.put("content", r.getContent());
            item.put("createTime", r.getCreateTime() != null
                    ? r.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : null);
            item.put("userId", r.getUserId());
            User u = userMap.get(r.getUserId());
            item.put("userName", u != null ? (u.getNickname() != null ? u.getNickname() : u.getUsername()) : "匿名");
            result.add(item);
        }
        return result;
    }
}
