package com.label.bookstore3399.dto;

public record UserProfileResponse(Long id,
                                  String account,
                                  String nickname,
                                  String avatarUrl,
                                  String tastePreferences,
                                  String role) {
}
