package com.label.bookstore3399.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("cooking_step")
public class CookingStep {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("dish_id")
    private Long dishId;

    @TableField("step_no")
    private Integer stepNo;

    private String content;

    @TableField("image_url")
    private String imageUrl;
}
