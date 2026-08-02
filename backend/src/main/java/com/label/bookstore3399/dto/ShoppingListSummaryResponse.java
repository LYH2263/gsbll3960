package com.label.bookstore3399.dto;

import java.time.LocalDateTime;

public record ShoppingListSummaryResponse(Long id,
                                          String name,
                                          LocalDateTime createdAt,
                                          Long totalItems,
                                          Long purchasedItems) {
}
