package com.label.bookstore3399.dto;

import java.math.BigDecimal;

public record DishIngredientResponse(Long ingredientId,
                                     String ingredientName,
                                     BigDecimal quantityValue,
                                     String quantityUnit) {
}
