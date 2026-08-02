package com.label.bookstore3399.dto;

import jakarta.validation.constraints.NotBlank;

public record DishEventRequest(@NotBlank(message = "事件类型不能为空") String eventType) {
}
