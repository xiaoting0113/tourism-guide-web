package com.example.tourismguideweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("guide_service")
public class GuideService {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("destination_id")
    private Long destinationId;

    @TableField("service_type")
    private String serviceType;

    @TableField("title")
    private String title;

    @TableField("description")
    private String description;

    @TableField("languages")
    private String languages;

    @TableField("available_dates")
    private String availableDates;

    @TableField("price")
    private BigDecimal price;

    @TableField("duration_hours")
    private Integer durationHours;

    @TableField("max_people")
    private Integer maxPeople;

    @TableField("booked_count")
    private Integer bookedCount;

    @TableField("status")
    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String guideName;

    @TableField(exist = false)
    private String guideAvatar;

    @TableField(exist = false)
    private String destinationName;
}
