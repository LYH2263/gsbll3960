package com.label.bookstore3399.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PurchaseNoteResponse(Long id,
                                   BigDecimal unitPrice,
                                   String purchaseLocation,
                                   String tips,
                                   LocalDateTime createdAt) {
}
