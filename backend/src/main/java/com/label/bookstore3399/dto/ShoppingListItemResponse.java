package com.label.bookstore3399.dto;

import java.math.BigDecimal;
import java.util.List;

public record ShoppingListItemResponse(Long itemId,
                                       Long ingredientId,
                                       String ingredientName,
                                       BigDecimal totalQuantityValue,
                                       String totalQuantityUnit,
                                       Boolean purchased,
                                       String buyingAdvice,
                                       List<PurchaseNoteResponse> historyNotes) {
}
