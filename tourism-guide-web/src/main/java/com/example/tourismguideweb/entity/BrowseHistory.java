package com.example.tourismguideweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("browse_history")
public class BrowseHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("destination_id")
    private Long destinationId;

    @TableField(value = "browse_time", fill = FieldFill.INSERT)
    private LocalDateTime browseTime;
}
