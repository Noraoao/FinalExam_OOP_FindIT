package com.findit.common.protocol;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared protocol constants and line-safe encoding helpers agreed upon by
 * Member A (Client) and Member B (Server).
 */
public final class Protocol {

    public static final String DEFAULT_HOST = "localhost";
    public static final int DEFAULT_PORT = 5050;
    public static final Charset CHARSET = StandardCharsets.UTF_8;
    public static final String DELIMITER = "|";

    // Commands
    public static final String CMD_HELLO = "HELLO";
    public static final String CMD_REGISTER = "REGISTER";
    public static final String CMD_LOGIN = "LOGIN";
    public static final String CMD_REPORT_LOST = "REPORT_LOST";
    public static final String CMD_REPORT_FOUND = "REPORT_FOUND";
    public static final String CMD_GET_ITEMS = "GET_ITEMS";
    public static final String CMD_SEARCH_ITEMS = "SEARCH_ITEMS";
    public static final String CMD_LOGOUT = "LOGOUT";

    // Responses
    public static final String RESP_WELCOME = "WELCOME";
    public static final String RESP_OK = "OK";
    public static final String RESP_ERROR = "ERROR";

    // Item status constants
    public static final String STATUS_LOST = "LOST";
    public static final String STATUS_FOUND = "FOUND";
    public static final String FILTER_ALL = "ALL";

    private Protocol() {
        // Prevent instantiation of constants class
    }

    /**
     * Escapes special framing characters (\, |, newlines) so any field stays safely on one line.
     */
    public static String escapeField(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '|') {
                sb.append("\\p");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                // Skip CR to normalize CRLF into LF
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Reverses {@link #escapeField(String)} back to the original text.
     */
    public static String unescapeField(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(i + 1);
                if (next == '\\') {
                    sb.append('\\');
                    i++;
                } else if (next == 'p') {
                    sb.append('|');
                    i++;
                } else if (next == 'n') {
                    sb.append('\n');
                    i++;
                } else {
                    sb.append(c);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Builds a single-line protocol message by escaping each field and joining with '|'.
     */
    public static String buildMessage(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append(DELIMITER);
            }
            sb.append(escapeField(parts[i]));
        }
        return sb.toString();
    }

    /**
     * Splits a protocol line on unescaped '|' delimiters and unescapes each field.
     */
    public static List<String> parseMessage(String line) {
        List<String> fields = new ArrayList<>();
        if (line == null) {
            return fields;
        }
        int start = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '|') {
                fields.add(unescapeField(line.substring(start, i)));
                start = i + 1;
            }
        }
        fields.add(unescapeField(line.substring(start)));
        return fields;
    }

    /**
     * Formats an OK response with optional payload fields.
     */
    public static String formatOk(String... payload) {
        String[] all = new String[payload.length + 1];
        all[0] = RESP_OK;
        System.arraycopy(payload, 0, all, 1, payload.length);
        return buildMessage(all);
    }

    /**
     * Formats an ERROR response on a single line.
     */
    public static String formatError(String message) {
        String safeMessage = (message == null || message.isBlank()) ? "Unknown error" : message;
        return buildMessage(RESP_ERROR, safeMessage);
    }
}
