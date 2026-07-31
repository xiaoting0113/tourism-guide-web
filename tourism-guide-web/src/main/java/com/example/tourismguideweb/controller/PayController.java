package com.example.tourismguideweb.controller;

import cn.hutool.core.util.IdUtil;
import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.entity.*;
import com.example.tourismguideweb.mapper.*;
import com.example.tourismguideweb.service.BookingService;
import com.example.tourismguideweb.service.OrderService;
import com.example.tourismguideweb.util.AlipayUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@Slf4j
@Api(tags = "支付接口")
@RestController
@RequestMapping("/api/pay")
@RequiredArgsConstructor
public class PayController {

    private final AlipayUtil alipayUtil;
    private final BookingService bookingService;
    private final OrderService orderService;
    private final GuideBookingMapper guideBookingMapper;
    private final ProductOrderMapper productOrderMapper;
    private final PayRecordMapper payRecordMapper;

    @ApiOperation("创建支付（向导预约）")
    @PostMapping("/create/booking")
    public Result<?> payBooking(@RequestParam Long bookingId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        GuideBooking booking = guideBookingMapper.selectById(bookingId);
        if (booking == null) return Result.error("订单不存在");
        if (!booking.getTouristId().equals(userId)) return Result.error("无权操作");
        if (booking.getStatus() != 1) return Result.error("订单状态不允许支付，请等待向导确认");

        String orderNo = "BOOKING_" + IdUtil.fastSimpleUUID();
        String html = alipayUtil.createPayPage(orderNo,
                "向导服务预约 #" + bookingId, booking.getTotalPrice().toString());

        // 记录支付
        PayRecord record = new PayRecord();
        record.setOrderType("GUIDE_BOOKING");
        record.setOrderId(bookingId);
        record.setUserId(userId);
        record.setAmount(booking.getTotalPrice());
        record.setPayMethod("ALIPAY");
        record.setTradeNo(orderNo);
        record.setStatus(0);
        payRecordMapper.insert(record);

        return Result.success(Map.of("payForm", html, "orderNo", orderNo));
    }

    @ApiOperation("创建支付（商品订单）")
    @PostMapping("/create/order")
    public Result<?> payOrder(@RequestParam Long orderId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ProductOrder order = productOrderMapper.selectById(orderId);
        if (order == null) return Result.error("订单不存在");
        if (!order.getUserId().equals(userId)) return Result.error("无权操作");

        String orderNo = "ORDER_" + IdUtil.fastSimpleUUID();
        String html = alipayUtil.createPayPage(orderNo,
                "商品订单 #" + orderId, order.getTotalPrice().toString());

        PayRecord record = new PayRecord();
        record.setOrderType("PRODUCT_ORDER");
        record.setOrderId(orderId);
        record.setUserId(userId);
        record.setAmount(order.getTotalPrice());
        record.setPayMethod("ALIPAY");
        record.setTradeNo(orderNo);
        record.setStatus(0);
        payRecordMapper.insert(record);

        return Result.success(Map.of("payForm", html, "orderNo", orderNo));
    }

    @ApiOperation("支付结果页面")
    @GetMapping("/return")
    public void payReturn(HttpServletResponse response) throws IOException {
        response.sendRedirect("http://localhost:5173/pay-result");
    }

    @ApiOperation("模拟支付完成（开发环境）")
    @PostMapping("/complete/booking/{bookingId}")
    public Result<?> completeBooking(@PathVariable Long bookingId) {
        bookingService.paySuccess(bookingId, "SIMULATED");
        return Result.success("支付完成");
    }

    @ApiOperation("支付宝异步通知")
    @PostMapping("/notify/alipay")
    public String alipayNotify(@RequestParam String out_trade_no,
                                @RequestParam String trade_status) {
        log.info("支付宝通知: orderNo={}, status={}", out_trade_no, trade_status);
        if ("TRADE_SUCCESS".equals(trade_status)) {
            // 查找支付记录并更新
            PayRecord record = payRecordMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PayRecord>()
                            .eq(PayRecord::getTradeNo, out_trade_no));
            if (record != null && record.getStatus() == 0) {
                record.setStatus(1);
                payRecordMapper.updateById(record);

                if ("GUIDE_BOOKING".equals(record.getOrderType())) {
                    bookingService.paySuccess(record.getOrderId(), out_trade_no);
                } else if ("PRODUCT_ORDER".equals(record.getOrderType())) {
                    orderService.paySuccess(record.getOrderId(), out_trade_no);
                }
            }
        }
        return "success";
    }
}
