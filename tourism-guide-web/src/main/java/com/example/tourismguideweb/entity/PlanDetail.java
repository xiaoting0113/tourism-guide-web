package com.example.tourismguideweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("plan_detail")
public class PlanDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("plan_id")
    private Long planId;

    @TableField("destination_id")
    private Long destinationId;

    @TableField("day_number")
    private Integer dayNumber;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("description")
    private String description;

    @TableField("tip")
    private String tip;

    @TableField("poi_data")
    private String poiData;
}
