package com.label.bookstore3399.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateShoppingItemRequest(@NotNull(message = "【采购清单】采购状态不能为空") Boolean purchased) {
}
