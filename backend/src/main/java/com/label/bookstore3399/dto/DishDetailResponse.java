package com.label.bookstore3399.dto;

import java.util.List;

public record DishDetailResponse(Long id,
                                 Long categoryId,
                                 String categoryName,
                                 String name,
                                 String imageUrl,
                                 String description,
                                 String flavorProfile,
                                 Integer difficultyLevel,
                                 Integer estimatedMinutes,
                                 List<Long> tagIds,
                                 List<String> tagNames,
                                 List<DishIngredientResponse> ingredients,
                                 List<CookingStepResponse> steps,
                                 Boolean editable,
                                 Boolean systemDish) {
}
