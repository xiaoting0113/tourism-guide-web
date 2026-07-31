package com.example.tourismguideweb.controller;

import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.service.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Api(tags = "商品订单接口")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @ApiOperation("商品列表")
    @GetMapping("/products")
    public Result<?> products(@RequestParam(required = false) Long merchantId,
                               @RequestParam(required = false) String category,
                               @RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(orderService.getProducts(merchantId, category, page, size));
    }

    @ApiOperation("商品详情")
    @GetMapping("/product/{productId}")
    public Result<?> productDetail(@PathVariable Long productId) {
        return Result.success(orderService.getProductDetail(productId));
    }

    @ApiOperation("创建订单")
    @PostMapping("/create")
    public Result<?> create(@RequestParam Long productId,
                             @RequestParam Integer quantity,
                             @RequestParam String receiverName,
                             @RequestParam String receiverPhone,
                             @RequestParam String receiverAddress,
                             HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(orderService.createOrder(
                productId, quantity, receiverName, receiverPhone, receiverAddress, userId));
    }

    @ApiOperation("我的订单")
    @GetMapping("/my")
    public Result<?> my(@RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size,
                         HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(orderService.getMyOrders(userId, page, size));
    }

    @ApiOperation("取消订单")
    @PutMapping("/cancel/{orderId}")
    public Result<?> cancel(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.cancelOrder(orderId, userId);
        return Result.success("取消成功");
    }
}
