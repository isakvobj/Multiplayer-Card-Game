package no.ntnu.it1901.gr2510.kortkompis.server.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.inject.Inject;
import io.quarkus.test.junit.QuarkusTest;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;
import org.eclipse.microprofile.jwt.Claims;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link TokenService}.
 */
@QuarkusTest
class TokenServiceTest {
    /**
     * Number of segments in a JWT token (header, payload, signature).
     */
    private static final int JWT_PARTS = 3;
    /**
     * Seconds in one day, used to bound token expiry assertions.
     */
    private static final long SECONDS_PER_DAY = 24L * 60 * 60;

    /**
     * Service under test.
     */
    @Inject
    TokenService tokenService;

    private static Map<String, Object> decodeJwtPayload(final String token)
        throws JsonProcessingException {
        String[] parts = token.split("\\.");
        assertEquals(JWT_PARTS, parts.length, "JWT must have 3 parts");
        byte[] jsonBytes = Base64.getUrlDecoder().decode(parts[1]);
        String json = new String(jsonBytes, StandardCharsets.UTF_8);

        ObjectMapper mapper = new ObjectMapper();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = mapper.readValue(json, Map.class);
        return map;
    }

    @Test
    void issueAccessToken_containsIssuerSubjectAndExpiry()
        throws JsonProcessingException {
        UserEntity user = new UserEntity();
        user.id = 1L;
        user.setUsername("alice");

        String token = tokenService.issueAccessToken(user);
        assertNotNull(token);
        assertEquals(JWT_PARTS, token.split("\\.").length, "looks like a JWT");

        Map<String, Object> payload = decodeJwtPayload(token);
        assertEquals("test-issuer", payload.get(Claims.iss.toString()));
        assertEquals("alice",
            payload.get(Claims.preferred_username.toString()));
        assertEquals("1", payload.get(Claims.sub.toString()));

        // exp claim should be in the future and within ~2 days
        Number exp = (Number) payload.get("exp");
        assertNotNull(exp, "exp must be present");
        long now = Instant.now().getEpochSecond();
        assertTrue(exp.longValue() > now, "exp should be in the future");
        assertTrue(exp.longValue() < now + 2 * SECONDS_PER_DAY,
            "exp should be within two days");
    }
}
