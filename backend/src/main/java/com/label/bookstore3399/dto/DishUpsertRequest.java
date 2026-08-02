package com.label.bookstore3399.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record DishUpsertRequest(@NotNull(message = "分类不能为空") Long categoryId,
                                @NotBlank(message = "菜品名称不能为空") @Size(max = 80, message = "菜品名称不能超过80字符") String name,
                                String imageUrl,
                                @Size(max = 500, message = "描述不能超过500字符") String description,
                                @Size(max = 120, message = "口味描述不能超过120字符") String flavorProfile,
                                @NotNull(message = "难度不能为空") @Min(value = 1, message = "难度范围1-5") @Max(value = 5, message = "难度范围1-5") Integer difficultyLevel,
                                @NotNull(message = "预计时长不能为空") @Min(value = 1, message = "预计时长至少1分钟") @Max(value = 240, message = "预计时长不能超过240分钟") Integer estimatedMinutes,
                                List<Long> tagIds,
                                @Valid @NotEmpty(message = "至少添加一个食材") List<DishIngredientRequest> ingredients,
                                @Valid @NotEmpty(message = "至少添加一个步骤") List<CookingStepRequest> steps) {
}
