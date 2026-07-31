package com.example.tourismguideweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pay_record")
public class PayRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单类型: GUIDE_BOOKING / PRODUCT_ORDER */
    @TableField("order_type")
    private String orderType;

    @TableField("order_id")
    private Long orderId;

    @TableField("user_id")
    private Long userId;

    @TableField("amount")
    private BigDecimal amount;

    @TableField("pay_method")
    private String payMethod;

    @TableField("trade_no")
    private String tradeNo;

    /** 支付状态: 0-待支付 1-成功 2-失败 */
    @TableField("status")
    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
