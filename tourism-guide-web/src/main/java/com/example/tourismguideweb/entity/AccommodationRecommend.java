package com.example.tourismguideweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("accommodation_recommend")
public class AccommodationRecommend {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("destination_id")
    private Long destinationId;

    @TableField("name")
    private String name;

    @TableField("description")
    private String description;

    @TableField("price_range")
    private String priceRange;

    @TableField("image_url")
    private String imageUrl;

    @TableField("address")
    private String address;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
