package org.example.context.auth;

import io.restassured.http.Cookies;

public class AuthContext {
    private static final ThreadLocal<Integer> customerId = new ThreadLocal<>();
    private static final ThreadLocal<Cookies> sessionCookies = new ThreadLocal<>();

    public static void setCustomerId(int id) {
        customerId.set(id);
    }

    public static int getCustomerId() {
        return customerId.get();
    }

    public static void setSessionCookies(Cookies cookies) {
        sessionCookies.set(cookies);
    }

    public static Cookies getSessionCookies() {
        return sessionCookies.get();
    }

    public static void clear() {
        customerId.remove();
        sessionCookies.remove();
    }
}
