package com.label.bookstore3399.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ShoppingListDetailResponse(Long id,
                                         String name,
                                         LocalDateTime createdAt,
                                         LocalDateTime updatedAt,
                                         List<ShoppingListItemResponse> items) {
}
