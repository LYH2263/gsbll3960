package com.label.bookstore3399.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CookingStepRequest(@NotNull(message = "步骤序号不能为空") @Min(value = 1, message = "步骤序号需从1开始") Integer stepNo,
                                 @NotBlank(message = "步骤说明不能为空") String content,
                                 String imageUrl) {
}
