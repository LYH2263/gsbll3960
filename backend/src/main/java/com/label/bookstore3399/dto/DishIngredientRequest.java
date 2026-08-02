package com.label.bookstore3399.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DishIngredientRequest(@NotNull(message = "食材ID不能为空") Long ingredientId,
                                    @NotNull(message = "用量不能为空") @DecimalMin(value = "0.01", message = "用量必须大于0") BigDecimal quantityValue,
                                    @NotBlank(message = "用量单位不能为空") String quantityUnit) {
}
