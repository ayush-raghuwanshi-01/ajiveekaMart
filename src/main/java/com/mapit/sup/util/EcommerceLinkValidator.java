package com.mapit.sup.util;

import java.net.URI;
import java.util.regex.Pattern;

public final class EcommerceLinkValidator {

    public static final int MAX_LENGTH = 64;
    private static final String AMAZON = "https://www.amazon.in/";
    private static final String FLIPKART = "https://www.flipkart.com/";
    private static final Pattern BLOCKED_IN_OTHER = Pattern.compile(
            "(^|\\.)(amazon\\.[a-z.]+|amzn\\.[a-z]+|a\\.co|flipkart\\.com|fkrt\\.[a-z]+)$");

    private EcommerceLinkValidator() {
    }

    /** Returns the first error message, or null when all filled links are valid. */
    public static String validate(String flipkart, String amazon, String other) {
        String error = check(flipkart, "Flipkart", FLIPKART);
        if (error == null) {
            error = check(amazon, "Amazon", AMAZON);
        }
        if (error == null) {
            error = check(other, "Other store", null);
        }
        return error;
    }

    private static String check(String link, String name, String prefix) {
        if (link == null || link.trim().isEmpty()) {
            return null;
        }
        String v = link.trim();
        if (v.length() > MAX_LENGTH) {
            return name + " link can be at most " + MAX_LENGTH + " characters. Please use a shorter link";
        }
        String host = null;
        try {
            URI uri = new URI(v);
            if (uri.getUserInfo() == null) {
                host = uri.getHost();
            }
        } catch (Exception e) {
            host = null;
        }
        if (host == null || !host.contains(".")) {
            return "Enter a valid " + name + " link";
        }
        if (prefix != null) {
            return v.startsWith(prefix) && v.length() > prefix.length() ? null
                    : name + " link must start with " + prefix;
        }
        if (!v.startsWith("https://")) {
            return "Other store link must start with https://";
        }
        if (BLOCKED_IN_OTHER.matcher(host.toLowerCase().replaceAll("\\.$", "")).find()) {
            return "Amazon and Flipkart links go in their own fields";
        }
        return null;
    }
}