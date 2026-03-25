package com.arctic.yourmod.client;

/**
 * Client-side session until sign-out (not secure; replace with a real backend for production).
 */
public final class TomiClientSession {
    private static boolean loggedIn;
    private static String username = "";

    private TomiClientSession() {}

    public static boolean isLoggedIn() {
        return loggedIn;
    }

    public static String getUsername() {
        return username;
    }

    public static void setSession(String user) {
        loggedIn = true;
        username = user != null ? user : "";
    }

    public static void clear() {
        loggedIn = false;
        username = "";
    }
}
