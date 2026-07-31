package com.example.tourismguideweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tourismguideweb.common.BusinessException;
import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.entity.Product;
import com.example.tourismguideweb.entity.ProductOrder;
import com.example.tourismguideweb.mapper.ProductMapper;
import com.example.tourismguideweb.mapper.ProductOrderMapper;
import com.example.tourismguideweb.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final ProductMapper productMapper;
    private final ProductOrderMapper orderMapper;

    @Override
    public List<Product> getProducts(Long merchantId, String category, Integer page, Integer size) {
        Page<Product> p = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .eq(merchantId != null, Product::getMerchantId, merchantId)
                .eq(category != null && !category.isEmpty(), Product::getCategory, category)
                .orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(p, wrapper).getRecords();
    }

    @Override
    public Product getProductDetail(Long productId) {
        return productMapper.selectById(productId);
    }

    @Override
    @Transactional
    public ProductOrder createOrder(Long productId, Integer quantity, String receiverName,
                                     String receiverPhone, String receiverAddress, Long userId) {
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException(400, "商品不可用");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException(400, "库存不足");
        }

        ProductOrder order = new ProductOrder();
        order.setProductId(productId);
        order.setUserId(userId);
        order.setQuantity(quantity);
        order.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        order.setStatus(0);
        orderMapper.insert(order);

        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, productId)
                .setSql("stock = stock - " + quantity));
        return order;
    }

    @Override
    public PageResult<ProductOrder> getMyOrders(Long userId, Integer page, Integer size) {
        Page<ProductOrder> p = new Page<>(page, size);
        Page<ProductOrder> result = orderMapper.selectPage(p,
                new LambdaQueryWrapper<ProductOrder>()
                        .eq(ProductOrder::getUserId, userId)
                        .orderByDesc(ProductOrder::getCreateTime));
        return PageResult.of(result);
    }

    @Override
    public void cancelOrder(Long orderId, Long userId) {
        ProductOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException(404, "订单不存在");
        if (!order.getUserId().equals(userId)) throw new BusinessException(403, "只能取消自己的订单");
        if (order.getStatus() != 0) throw new BusinessException(400, "订单状态不允许取消");
        order.setStatus(4);
        orderMapper.updateById(order);
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, order.getProductId())
                .setSql("stock = stock + " + order.getQuantity()));
    }

    @Override
    public void paySuccess(Long orderId, String tradeNo) {
        ProductOrder order = orderMapper.selectById(orderId);
        if (order != null && order.getStatus() == 0) {
            order.setStatus(1);
            orderMapper.updateById(order);
        }
    }
}
