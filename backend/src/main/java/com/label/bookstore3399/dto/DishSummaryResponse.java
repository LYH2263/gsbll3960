package com.label.bookstore3399.dto;

import java.util.List;

public record DishSummaryResponse(Long id,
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
                                  Boolean editable,
                                  Boolean systemDish) {
}
