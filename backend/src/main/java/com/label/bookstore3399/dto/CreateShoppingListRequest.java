package com.label.bookstore3399.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record CreateShoppingListRequest(@Size(max = 80, message = "清单名称不能超过80字符") String name,
                                        @NotEmpty(message = "【采购清单】至少选择一个菜品") List<Long> dishIds,
                                        Map<Long, BigDecimal> servingsByDish) {
}
