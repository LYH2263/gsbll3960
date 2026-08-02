package com.label.bookstore3399.security;

public final class AuthContext {

    private static final ThreadLocal<JwtService.JwtPrincipal> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(JwtService.JwtPrincipal principal) {
        HOLDER.set(principal);
    }

    public static JwtService.JwtPrincipal get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
