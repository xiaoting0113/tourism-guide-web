package com.example.tourismguideweb.controller;

import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.dto.BookingDTO;
import com.example.tourismguideweb.service.BookingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Api(tags = "向导预约接口")
@RestController
@RequestMapping("/api/booking")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @ApiOperation("获取向导列表（聚合）")
    @GetMapping("/guides")
    public Result<?> guides() {
        return Result.success(bookingService.getGuides());
    }

    @ApiOperation("获取向导服务列表")
    @GetMapping("/services")
    public Result<?> services(@RequestParam(required = false) Long destinationId,
                                @RequestParam(required = false) Long userId) {
        if (userId != null) {
            return Result.success(bookingService.getServicesByGuide(userId));
        }
        return Result.success(bookingService.getGuideServices(destinationId));
    }

    @ApiOperation("创建预约")
    @PostMapping("/create")
    public Result<?> create(@Valid @RequestBody BookingDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(bookingService.createBooking(dto, userId));
    }

    @ApiOperation("我的预约列表（游客视角）")
    @GetMapping("/my")
    public Result<?> my(@RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size,
                         HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(bookingService.getMyBookings(userId, page, size));
    }

    @ApiOperation("向导的订单列表（向导视角）")
    @GetMapping("/guide")
    public Result<?> guide(@RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size,
                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(bookingService.getGuideBookings(userId, page, size));
    }

    @ApiOperation("预约详情")
    @GetMapping("/detail/{bookingId}")
    public Result<?> detail(@PathVariable Long bookingId) {
        return Result.success(bookingService.getBookingDetail(bookingId));
    }

    @ApiOperation("取消预约")
    @PutMapping("/cancel/{bookingId}")
    public Result<?> cancel(@PathVariable Long bookingId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        bookingService.cancelBooking(bookingId, userId);
        return Result.success("取消成功");
    }

    @ApiOperation("向导确认预约")
    @PutMapping("/confirm/{bookingId}")
    public Result<?> confirm(@PathVariable Long bookingId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        bookingService.confirmBooking(bookingId, userId);
        return Result.success("已确认");
    }

    @ApiOperation("获取向导的评价列表")
    @GetMapping("/guide-reviews")
    public Result<?> guideReviews(@RequestParam Long guideUserId) {
        return Result.success(bookingService.getGuideReviews(guideUserId));
    }

    @ApiOperation("删除已取消的预约")
    @DeleteMapping("/delete/{bookingId}")
    public Result<?> delete(@PathVariable Long bookingId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        bookingService.deleteBooking(bookingId, userId);
        return Result.success("已删除");
    }

}
