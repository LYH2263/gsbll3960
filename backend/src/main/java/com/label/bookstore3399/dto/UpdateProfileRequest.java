package com.label.bookstore3399.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(@Size(min = 2, max = 30, message = "昵称长度需要2-30位") String nickname,
                                   String avatarUrl,
                                   String tastePreferences,
                                   @Size(min = 6, max = 32, message = "新密码长度需要6-32位") String newPassword) {
}
