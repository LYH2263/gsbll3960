package com.label.bookstore3399.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("shopping_list_item")
public class ShoppingListItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("shopping_list_id")
    private Long shoppingListId;

    @TableField("ingredient_id")
    private Long ingredientId;

    @TableField("total_quantity_value")
    private BigDecimal totalQuantityValue;

    @TableField("total_quantity_unit")
    private String totalQuantityUnit;

    private Boolean purchased;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
