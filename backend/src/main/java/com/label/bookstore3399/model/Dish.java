package com.label.bookstore3399.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("dish")
public class Dish {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("category_id")
    private Long categoryId;

    private String name;

    @TableField("image_url")
    private String imageUrl;

    private String description;

    @TableField("difficulty_level")
    private Integer difficultyLevel;

    @TableField("estimated_minutes")
    private Integer estimatedMinutes;

    @TableField("flavor_profile")
    private String flavorProfile;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
