package com.example.tourismguideweb.service;

import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.entity.Product;
import com.example.tourismguideweb.entity.ProductOrder;

import java.util.List;

public interface OrderService {

    List<Product> getProducts(Long merchantId, String category, Integer page, Integer size);

    Product getProductDetail(Long productId);

    ProductOrder createOrder(Long productId, Integer quantity, String receiverName,
                             String receiverPhone, String receiverAddress, Long userId);

    PageResult<ProductOrder> getMyOrders(Long userId, Integer page, Integer size);

    void cancelOrder(Long orderId, Long userId);

    void paySuccess(Long orderId, String tradeNo);
}
