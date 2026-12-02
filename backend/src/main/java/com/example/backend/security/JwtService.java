package com.example.backend.security;

import com.example.backend.model.Utilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JwtService {
    private static final Pattern SUB = Pattern.compile("\"sub\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern EMAIL = Pattern.compile("\"email\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern ROLE = Pattern.compile("\"role\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern ETAB = Pattern.compile("\"etab\"\\s*:\\s*(null|\\d+)");
    private static final Pattern EXP = Pattern.compile("\"exp\"\\s*:\\s*(\\d+)");

    private final byte[] secret;
    private final long expirationSeconds;

    public JwtService(
            @Value("${app.jwt.secret:QueueFree-development-secret-change-me-please-32chars}") String secret,
            @Value("${app.jwt.expiration-minutes:1440}") long expirationMinutes) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("Le secret JWT doit contenir au moins 32 octets");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = Math.max(1, expirationMinutes) * 60;
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    public String generate(Utilisateur utilisateur) {
        String header = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        long now = Instant.now().getEpochSecond();
        long exp = now + expirationSeconds;
        String role = utilisateur.getRole() == null ? "" : utilisateur.getRole().getNom();
        Integer etab = utilisateur.getEtablissement() == null
                ? null : utilisateur.getEtablissement().getIdEtablissement();
        String payload = encode("{"
                + "\"sub\":\"" + utilisateur.getIdUtilisateur() + "\","
                + "\"email\":\"" + escape(utilisateur.getEmail()) + "\","
                + "\"role\":\"" + escape(role) + "\","
                + "\"etab\":" + (etab == null ? "null" : etab) + ","
                + "\"iat\":" + now + ","
                + "\"exp\":" + exp
                + "}");
        String signature = sign(header + "." + payload);
        return header + "." + payload + "." + signature;
    }

    public Optional<JwtClaims> parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return Optional.empty();
            }
            String expected = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }
            String payload = new String(Base64.getUrlDecoder().decode(pad(parts[1])), StandardCharsets.UTF_8);
            Matcher sub = SUB.matcher(payload);
            Matcher role = ROLE.matcher(payload);
            Matcher exp = EXP.matcher(payload);
            if (!sub.find() || !role.find() || !exp.find()) {
                return Optional.empty();
            }
            long expiresAt = Long.parseLong(exp.group(1));
            if (expiresAt <= Instant.now().getEpochSecond()) {
                return Optional.empty();
            }
            Matcher email = EMAIL.matcher(payload);
            Matcher etab = ETAB.matcher(payload);
            Integer etabId = null;
            if (etab.find() && !"null".equals(etab.group(1))) {
                etabId = Integer.parseInt(etab.group(1));
            }
            return Optional.of(new JwtClaims(
                    Integer.parseInt(sub.group(1)),
                    email.find() ? email.group(1) : "",
                    role.group(1),
                    etabId,
                    expiresAt
            ));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            byte[] digest = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("Impossible de signer le jeton JWT", ex);
        }
    }

    private String encode(String content) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(content.getBytes(StandardCharsets.UTF_8));
    }

    private String pad(String value) {
        int remainder = value.length() % 4;
        return remainder == 0 ? value : value + "====".substring(remainder);
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
