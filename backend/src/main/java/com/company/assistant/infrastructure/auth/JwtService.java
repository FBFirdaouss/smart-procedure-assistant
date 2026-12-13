package com.company.assistant.infrastructure.auth;

import com.company.assistant.domain.model.AgentPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

/**
 * Jeton signé HMAC-SHA256 (format base64url(payload).base64url(signature)),
 * payload = email|nom|departement|role|expirationEpoch. Aucune dépendance externe.
 */
@Service
@Profile("!prod")
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-hours:8}")
    private long expirationHours;

    public String issue(AgentPrincipal agent) {
        long exp = Instant.now().getEpochSecond() + expirationHours * 3600;
        String payload = String.join("|", agent.email(), agent.name(), agent.department(), agent.role(),
                String.valueOf(exp));
        String encoded = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return encoded + "." + sign(encoded);
    }

    public AgentPrincipal parse(String token) {
        String[] parts = token.split("\\.", 2);
        if (parts.length != 2) throw new IllegalArgumentException("Jeton invalide");
        if (!sign(parts[0]).equals(parts[1])) throw new IllegalArgumentException("Signature invalide");
        String payload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        String[] f = payload.split("\\|", -1);
        if (f.length != 5) throw new IllegalArgumentException("Jeton mal formé");
        if (Long.parseLong(f[4]) < Instant.now().getEpochSecond()) {
            throw new IllegalArgumentException("Jeton expiré");
        }
        return new AgentPrincipal(f[0], f[1], f[2], f[3]);
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
