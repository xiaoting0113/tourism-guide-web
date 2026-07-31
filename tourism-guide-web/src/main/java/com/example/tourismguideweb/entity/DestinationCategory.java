package com.example.tourismguideweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("destination_category")
public class DestinationCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("sort_order")
    private Integer sortOrder;
}
