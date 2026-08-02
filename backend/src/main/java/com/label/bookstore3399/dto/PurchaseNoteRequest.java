package com.label.bookstore3399.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PurchaseNoteRequest(@NotNull(message = "单价不能为空") @DecimalMin(value = "0.01", message = "单价必须大于0") BigDecimal unitPrice,
                                  @Size(max = 80, message = "购买地点不能超过80字符") String purchaseLocation,
                                  @Size(max = 300, message = "采购经验不能超过300字符") String tips) {
}
