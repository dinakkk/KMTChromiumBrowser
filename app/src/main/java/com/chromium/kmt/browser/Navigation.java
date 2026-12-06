package com.chromium.kmt.browser;

import java.net.URI;
import java.net.URLEncoder;
import java.util.Locale;

/** Omnibox resolution shared with the JVM unit tests. */
public final class Navigation {
    public static final String HOME = "file:///android_asset/home.html";
    private Navigation() {}
    public static String resolve(String input) {
        String query = input.trim();
        if (query.isEmpty()) return HOME;
        String lower = query.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://"))
            return isWebUrl(query) ? query : null;
        if (!query.matches(".*\\s.*") && isWebUrl("https://" + query)
                && (query.contains(".") || lower.startsWith("localhost") || query.startsWith("[")))
            return "https://" + query;
        if (query.matches("^[a-zA-Z][a-zA-Z0-9+.-]*:.*")) return null;
        try {
            return "https://www.kmt.org.tw/search?q="
                    + URLEncoder.encode(query, "UTF-8").replace("+", "%20");
        } catch (java.io.UnsupportedEncodingException impossible) {
            throw new AssertionError(impossible);
        }
    }
    public static boolean isWebUrl(String url) {
        try {
            URI uri = new URI(url);
            return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null;
        } catch (Exception invalid) { return false; }
    }
}
