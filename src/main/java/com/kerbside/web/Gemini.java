package com.kerbside.web;

import com.google.gson.*;
import com.kerbside.store.Settings;
import java.net.URI;
import java.net.http.*;
import java.sql.SQLException;
import java.time.Duration;
import java.util.*;

final class Gemini {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    /** Key from the GEMINI_API_KEY environment variable, a -DGEMINI_API_KEY JVM option, or GEMINI_API_KEY=... in the .env file next to the database. */
    static String external() {
        String e = System.getenv("GEMINI_API_KEY");
        if (e == null || e.isBlank()) e = System.getProperty("GEMINI_API_KEY");
        if (e == null || e.isBlank()) try {
            java.nio.file.Path p = java.nio.file.Paths.get(System.getProperty("kerbside.db", System.getProperty("user.home") + "/.kerbside/kerbside.db")).toAbsolutePath().getParent().resolve(".env");
            if (java.nio.file.Files.exists(p)) for (String l : java.nio.file.Files.readAllLines(p)) { l = l.trim(); if (l.startsWith("GEMINI_API_KEY=")) e = l.substring(15).trim().replaceAll("^[\"']|[\"']$", ""); }
        } catch (Exception ignored) { }
        return e == null ? "" : e.trim();
    }
    static String key() throws SQLException {
        String ext = external();
        return !ext.isEmpty() ? ext : com.kerbside.store.Secrets.decrypt(Settings.get("gemini_key", ""));
    }
    private static Map<String, Object> msg(String role, String text) { return Map.of("role", role, "parts", List.of(Map.of("text", text))); }
    static boolean fromEnv() { return !external().isEmpty(); }
    static String ask(String key, String system, String history, String q) throws Exception {
        List<Object> contents = new ArrayList<>();
        if (history != null && history.length() < 40_000)
            for (JsonElement e : JsonParser.parseString(history).getAsJsonArray()) {
                JsonObject o = e.getAsJsonObject();
                { String role = "model".equals(o.get("role").getAsString()) ? "model" : "user"; if (!contents.isEmpty() || role.equals("user")) contents.add(msg(role, o.get("text").getAsString())); }
            }
        contents.add(msg("user", q));
        String model = Settings.get("gemini_model", "gemini-flash-latest");
        HttpRequest r = HttpRequest.newBuilder(URI.create("https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent"))
                .timeout(Duration.ofSeconds(45)).header("Content-Type", "application/json").header("x-goog-api-key", key)
                .POST(HttpRequest.BodyPublishers.ofString(Web.GSON.toJson(Map.of("system_instruction", Map.of("parts", List.of(Map.of("text", system))), "contents", contents)))).build();
        HttpResponse<String> res = HTTP.send(r, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) {
            String m = "error " + res.statusCode();
            try { m += ": " + JsonParser.parseString(res.body()).getAsJsonObject().getAsJsonObject("error").get("message").getAsString(); } catch (Exception ignored) { }
            throw new IllegalStateException(m.length() > 180 ? m.substring(0, 180) : m);
        }
        JsonArray cands = JsonParser.parseString(res.body()).getAsJsonObject().getAsJsonArray("candidates");
        if (cands == null || cands.isEmpty() || !cands.get(0).getAsJsonObject().has("content")) throw new IllegalStateException("the reply was empty or blocked, try rephrasing");
        StringBuilder out = new StringBuilder();
        for (JsonElement p : JsonParser.parseString(res.body()).getAsJsonObject().getAsJsonArray("candidates").get(0).getAsJsonObject().getAsJsonObject("content").getAsJsonArray("parts"))
            if (p.getAsJsonObject().has("text")) out.append(p.getAsJsonObject().get("text").getAsString());
        return out.toString().trim();
    }
}
