package com.example.backend.service;

import com.example.backend.model.Appareil;
import com.example.backend.repository.AppareilRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class ExpoPushService {
    private static final Logger log = LoggerFactory.getLogger(ExpoPushService.class);
    private static final String ENDPOINT = "https://exp.host/--/api/v2/push/send";

    private final AppareilRepository appareilRepository;
    private final boolean enabled;
    private final HttpClient client;

    public ExpoPushService(
            AppareilRepository appareilRepository,
            @Value("${app.expo.push.enabled:true}") boolean enabled) {
        this.appareilRepository = appareilRepository;
        this.enabled = enabled;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    public void sendToUser(Integer idUtilisateur, String titre, String message, Map<String, Object> data) {
        if (!enabled || idUtilisateur == null) {
            return;
        }
        List<Appareil> appareils = appareilRepository.findByUtilisateurIdUtilisateurAndActifTrue(idUtilisateur);
        for (Appareil appareil : appareils) {
            try {
                sendOne(appareil, titre, message, data);
            } catch (Exception ex) {
                log.warn("Envoi push Expo impossible pour l'appareil {}", appareil.getIdAppareil(), ex);
            }
        }
    }

    private void sendOne(Appareil appareil, String titre, String message, Map<String, Object> data)
            throws Exception {
        String payload = "{"
                + "\"to\":\"" + escape(appareil.getTokenPush()) + "\","
                + "\"title\":\"" + escape(titre) + "\","
                + "\"body\":\"" + escape(message) + "\","
                + "\"sound\":\"default\","
                + "\"data\":" + toJson(data)
                + "}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(ENDPOINT))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body() == null ? "" : response.body();
        if (body.contains("DeviceNotRegistered")) {
            appareil.setActif(false);
            appareilRepository.save(appareil);
        } else if (response.statusCode() >= 400) {
            log.warn("Expo a repondu {} pour l'appareil {} : {}", response.statusCode(),
                    appareil.getIdAppareil(), body);
        }
    }

    private static String toJson(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            return "{}";
        }
        StringBuilder builder = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            if (!first) {
                builder.append(',');
            }
            first = false;
            builder.append('"').append(escape(entry.getKey())).append("\":");
            Object value = entry.getValue();
            if (value == null) {
                builder.append("null");
            } else if (value instanceof Number || value instanceof Boolean) {
                builder.append(value);
            } else {
                builder.append('"').append(escape(String.valueOf(value))).append('"');
            }
        }
        return builder.append('}').toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.toString();
    }
}
