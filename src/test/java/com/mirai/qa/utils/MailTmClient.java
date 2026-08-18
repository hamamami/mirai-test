package com.mirai.qa.utils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MailTmClient {

    private static final Logger log = LoggerFactory.getLogger(MailTmClient.class);

    public record Email(String id, String timestamp, String content) {}

    private static final String BASE = "https://api.mail.tm";

    private final HttpClient http = HttpClient.newHttpClient();
    private final String address;
    private final String password;
    private String token;

    public MailTmClient(String address, String password) throws Exception {
        this.address = address;
        this.password = password;
        this.token = fetchToken();
        log.debug("Authenticated as {}", address);
    }

    /** Returns raw JSON list of messages in the inbox. */
    public String getInbox() throws Exception {
        return get(BASE + "/messages");
    }

    /** Returns raw JSON of a specific message by ID. */
    public String getMessage(String messageId) throws Exception {
        return get(BASE + "/messages/" + messageId);
    }

    /** Polls inbox until a new email containing subject arrives (timeout: 60s), then returns it. */
    public Email waitForEmail(String subject) throws Exception {
        Set<String> existingIds = parseMessages(getInbox()).stream()
            .map(m -> m[0])
            .collect(Collectors.toSet());
        log.debug("Polling for email with subject containing '{}' ({} existing messages ignored)", subject, existingIds.size());
        Instant deadline = Instant.now().plusSeconds(60);
        while (Instant.now().isBefore(deadline)) {
            Thread.sleep(2000);
            Email found = parseMessages(getInbox()).stream()
                .filter(m -> !existingIds.contains(m[0]))
                .filter(m -> m[1].contains(subject))
                .max(Comparator.comparing(m -> OffsetDateTime.parse(m[2]).toInstant()))
                .map(m -> {
                    try { return new Email(m[0], m[2], getMailContent(m[0])); }
                    catch (Exception e) { throw new RuntimeException(e); }
                })
                .orElse(null);
            if (found != null) {
                log.debug("Email found: {}", found.timestamp());
                return found;
            }
        }
        log.warn("Timed out waiting for email with subject '{}'", subject);
        return null;
    }

    public static String extractOtp(String content) {
        Matcher m = Pattern.compile("\\b(\\d{4,8})\\b").matcher(content);
        return m.find() ? m.group(1) : null;
    }

    public String getMailContent(String messageId) throws Exception {
        String json = getMessage(messageId);
        Matcher m = Pattern.compile("\"text\"\\s*:\\s*\"(.*?)\"(?=\\s*[,}])", Pattern.DOTALL).matcher(json);
        return m.find() ? m.group(1).replace("\\n", "\n").replace("\\\"", "\"") : "";
    }

    /** Returns list of [id, subject, createdAt] per message. */
    private List<String[]> parseMessages(String json) {
        Matcher m = Pattern.compile(
            "\"id\"\\s*:\\s*\"([^\"]+)\".*?\"subject\"\\s*:\\s*\"([^\"]+)\".*?\"createdAt\"\\s*:\\s*\"([^\"]+)\"",
            Pattern.DOTALL).matcher(json);
        List<String[]> result = new ArrayList<>();
        while (m.find()) result.add(new String[]{m.group(1), m.group(2), m.group(3)});
        return result;
    }

    private String fetchToken() throws Exception {
        String body = "{\"address\":\"" + address + "\",\"password\":\"" + password + "\"}";
        HttpResponse<String> res = post(BASE + "/token", body, null);
        if (res.statusCode() != 200) throw new RuntimeException("Auth failed: " + res.body());
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"(.*?)\"").matcher(res.body());
        if (!m.find()) throw new RuntimeException("No token in auth response");
        return m.group(1);
    }

    private String get(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new RuntimeException("Mail API error " + res.statusCode() + ": " + res.body());
        return res.body();
    }

    private HttpResponse<String> post(String url, String jsonBody, String authToken) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody));
        if (authToken != null) builder.header("Authorization", "Bearer " + authToken);
        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}