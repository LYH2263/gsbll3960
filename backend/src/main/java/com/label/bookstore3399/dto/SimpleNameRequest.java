package com.label.bookstore3399.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SimpleNameRequest(@NotBlank(message = "名称不能为空") @Size(max = 50, message = "名称长度不能超过50") String name) {
}
