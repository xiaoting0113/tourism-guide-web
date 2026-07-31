package com.example.tourismguideweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sms_log")
public class SmsLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("phone")
    private String phone;

    @TableField("content")
    private String content;

    @TableField("result")
    private String result;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
