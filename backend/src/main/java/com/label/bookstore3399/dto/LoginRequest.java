package com.label.bookstore3399.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(@NotBlank(message = "账号不能为空") String account,
                           @NotBlank(message = "密码不能为空") @Size(min = 6, max = 32, message = "密码长度需要6-32位") String password) {
}
