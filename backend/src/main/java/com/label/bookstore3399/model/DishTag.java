package com.label.bookstore3399.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("dish_tag")
public class DishTag {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("dish_id")
    private Long dishId;

    @TableField("tag_id")
    private Long tagId;
}
