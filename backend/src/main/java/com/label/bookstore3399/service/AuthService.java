package com.label.bookstore3399.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.label.bookstore3399.api.AppException;
import com.label.bookstore3399.dto.AuthResponse;
import com.label.bookstore3399.dto.LoginRequest;
import com.label.bookstore3399.dto.RegisterRequest;
import com.label.bookstore3399.dto.UpdateProfileRequest;
import com.label.bookstore3399.dto.UserProfileResponse;
import com.label.bookstore3399.mapper.UserMapper;
import com.label.bookstore3399.model.Role;
import com.label.bookstore3399.model.User;
import com.label.bookstore3399.security.AuthContext;
import com.label.bookstore3399.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String account = normalizeAccount(request.account());
        validateAccount(account);

        User existed = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getAccount, account)
                .last("limit 1"));
        if (existed != null) {
            throw new AppException(400, "账号已存在");
        }

        User user = new User();
        user.setAccount(account);
        user.setNickname(request.nickname().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setAvatarUrl("https://images.unsplash.com/photo-1542909168-82c3e7fdca5c?auto=format&fit=crop&w=200&q=80");
        user.setTastePreferences("微辣,家常");
        userMapper.insert(user);
        return new AuthResponse(jwtService.createToken(user), toProfile(user));
    }

    public AuthResponse login(LoginRequest request) {
        String account = normalizeAccount(request.account());
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getAccount, account)
                .last("limit 1"));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new AppException(400, "账号或密码错误");
        }
        return new AuthResponse(jwtService.createToken(user), toProfile(user));
    }

    public User requireUser() {
        JwtService.JwtPrincipal principal = AuthContext.get();
        if (principal == null) {
            throw new AppException(401, "请先登录");
        }
        User user = userMapper.selectById(principal.userId());
        if (user == null) {
            throw new AppException(401, "用户不存在或登录已过期");
        }
        return user;
    }

    public UserProfileResponse getProfile() {
        return toProfile(requireUser());
    }

    @Transactional
    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        User user = requireUser();
        boolean changed = false;

        if (StringUtils.hasText(request.nickname())) {
            user.setNickname(request.nickname().trim());
            changed = true;
        }
        String avatarUrl = ImageUrlPolicy.requireUnsplashOrNull(request.avatarUrl(), "头像");
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
            changed = true;
        }
        if (request.tastePreferences() != null) {
            user.setTastePreferences(request.tastePreferences().trim());
            changed = true;
        }
        if (StringUtils.hasText(request.newPassword())) {
            user.setPasswordHash(passwordEncoder.encode(request.newPassword().trim()));
            changed = true;
        }

        if (!changed) {
            throw new AppException(400, "未提交可更新字段");
        }

        userMapper.updateById(user);
        return toProfile(userMapper.selectById(user.getId()));
    }

    private UserProfileResponse toProfile(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getAccount(),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getTastePreferences(),
                user.getRole().name()
        );
    }

    private String normalizeAccount(String account) {
        return account == null ? "" : account.trim();
    }

    private void validateAccount(String account) {
        if (!PHONE_PATTERN.matcher(account).matches() && !EMAIL_PATTERN.matcher(account).matches()) {
            throw new AppException(400, "账号需为手机号或邮箱");
        }
    }
}
