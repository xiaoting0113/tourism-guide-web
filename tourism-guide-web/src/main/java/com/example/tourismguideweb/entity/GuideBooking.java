package com.example.tourismguideweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("guide_booking")
public class GuideBooking {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("service_id")
    private Long serviceId;

    @TableField("tourist_id")
    private Long touristId;

    @TableField("booking_date")
    private LocalDate bookingDate;

    @TableField("people_count")
    private Integer peopleCount;

    @TableField("total_price")
    private BigDecimal totalPrice;

    @TableField("contact_name")
    private String contactName;

    @TableField("contact_phone")
    private String contactPhone;

    @TableField("remark")
    private String remark;

    /** 状态: 0-待支付 1-已支付 2-进行中 3-已完成 4-已取消 */
    @TableField("status")
    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
