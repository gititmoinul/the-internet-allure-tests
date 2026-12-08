package com.example.theinternet.config;

public final class Config {
    private Config() {
    }

    public static String baseUrl() {
        String url = System.getProperty("base.url", "https://the-internet.herokuapp.com");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(System.getProperty("headless", "false"));
    }
}
