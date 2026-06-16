package com.guofan.common;

public class UserContext {
    private static final ThreadLocal<Long> userHolder = new ThreadLocal<>();
    public static void set(Long userId) {
        userHolder.set(userId);
    }

    public static Long getUserId() {
        return userHolder.get();
    }

    public static void remove() {
        userHolder.remove();
    }
}
