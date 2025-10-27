package no.ntnu.it1901.gr2510.kortkompis.server.services;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Service for issuing JWT tokens.
 */
@ApplicationScoped
public final class TokenService {
    /**
     * The issuer of the JWT tokens.
     */
    @ConfigProperty(name = "mp.jwt.verify.issuer")
    private String issuer;

    /**
     * Issues a JWT access token for the given user.
     *
     * @param principal the user for whom the token is issued
     * @return a signed and encrypted JWT access token as a String
     */
    public String issueAccessToken(final UserEntity principal) {
        return Jwt.issuer(this.issuer)
            .subject(principal.id.toString())
            .preferredUserName(principal.getUsername())
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plus(1, ChronoUnit.DAYS))
            .groups(AuthService.ROLE_USER)
            .sign();
    }
}
