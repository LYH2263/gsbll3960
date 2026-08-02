package com.label.bookstore3399.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("purchase_note")
public class PurchaseNote {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("ingredient_id")
    private Long ingredientId;

    @TableField("unit_price")
    private BigDecimal unitPrice;

    @TableField("purchase_location")
    private String purchaseLocation;

    private String tips;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
