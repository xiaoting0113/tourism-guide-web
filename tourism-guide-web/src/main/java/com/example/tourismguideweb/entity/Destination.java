package com.example.tourismguideweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("destination")
public class Destination {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("description")
    private String description;

    @TableField("province")
    private String province;

    @TableField("city")
    private String city;

    @TableField("address")
    private String address;

    @TableField("longitude")
    private BigDecimal longitude;

    @TableField("latitude")
    private BigDecimal latitude;

    @TableField("category_id")
    private Long categoryId;

    /** 主题ID列表，逗号分隔：1,2,3 */
    @TableField("theme_ids")
    private String themeIds;

    /** 适宜季节ID列表，逗号分隔 */
    @TableField("season_ids")
    private String seasonIds;

    @TableField("image_url")
    private String imageUrl;

    @TableField("price_range")
    private String priceRange;

    @TableField("open_time")
    private String openTime;

    @TableField("ticket_info")
    private String ticketInfo;

    @TableField("transportation")
    private String transportation;

    @TableField("tips")
    private String tips;

    @TableField("duration_days")
    private Double durationDays;

    @TableField("status")
    private Integer status;

    @TableField("view_count")
    private Integer viewCount;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
