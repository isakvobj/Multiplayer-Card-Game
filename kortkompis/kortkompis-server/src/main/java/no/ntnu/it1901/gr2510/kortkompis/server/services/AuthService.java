package no.ntnu.it1901.gr2510.kortkompis.server.services;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
import io.quarkus.security.UnauthorizedException;
import io.smallrye.jwt.auth.principal.JWTCallerPrincipal;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.BadRequestException;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.repository.UserRepository;

/**
 * Service for handling authentication and user management.
 */
@ApplicationScoped
public final class AuthService {
    /**
     * Role name for regular users.
     */
    public static final String ROLE_USER = "user";

    /**
     * Iterations parameter for Argon2.
     */
    private static final int ARGON2_ITERATIONS = 1;

    /**
     * Memory size parameter for Argon2.
     */
    private static final int ARGON2_MEMORY_KIB = 47104;

    /**
     * Parallelism parameter for Argon2.
     */
    private static final int ARGON2_PARALLELISM = 1;

    /**
     * Reusable instance of Argon2.
     */
    private final Argon2 argon2 =
        Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);

    /**
     * Repository containing user data for all users.
     */
    @Inject
    private UserRepository repository;

    /**
     * Checks if login is valid.
     *
     * @param username the given login username
     * @param password the given login password
     * @return an {@link Uni} of the {@link UserEntity} of the user with the
     * given username and password, otherwise a failure variant with
     * {@link IllegalArgumentException}
     */
    public Uni<UserEntity> login(final String username, final String password) {
        return this.repository.findByUsername(username)
            .onItem().ifNull()
            .failWith(() -> new BadRequestException("Invalid username"))
            .onItem().transformToUni(user ->
                verifyPassword(user.getPasswordHash(), password)
                    ? Uni.createFrom().item(user)
                    : Uni.createFrom().failure(new BadRequestException(
                    "Invalid password"))
            );
    }

    /**
     * Creates a new user.
     *
     * @param username        the username of the user
     * @param password        the password of the user
     * @param confirmPassword password confirmation
     * @return {@link Uni} of the created {@link UserEntity}. It's a failure
     * of type {@link IllegalArgumentException} if the username or the
     * password is invalid, or if {@code confirmPassword} does not match
     * {@code password}.
     */
    public Uni<UserEntity> newUser(final String username, final String password,
                                   final String confirmPassword) {
        if (!this.validateUsername(username)) {
            return Uni.createFrom()
                .failure(new BadRequestException("Invalid username. Valid "
                    + "symbols in username: [0-9, a-z, A-Z, _]"));
        }
        if (!this.validatePassword(password)) {
            return Uni.createFrom()
                .failure(new BadRequestException("Invalid password"));
        }
        if (!password.equals(confirmPassword)) {
            return Uni.createFrom()
                .failure(new BadRequestException("Passwords are not "
                    + "equal"));
        }

        String passwordHash = this.hashPassword(password);

        var user = new UserEntity();
        user.setUsername(username);
        user.setPasswordHash(passwordHash);

        return this.repository.persistAndFlush(user);
    }

    /**
     * Gets the user from the security context.
     *
     * @param securityContext the security context
     * @return a {@link Uni} of the {@link UserEntity} associated with the
     * {@code securityContext}
     */
    public Uni<UserEntity> getUser(final SecurityContext securityContext) {
        var jwt = (JWTCallerPrincipal) securityContext.getUserPrincipal();
        var sub = Long.parseLong(jwt.getSubject());

        return this.repository.findById(sub)
            .onItem()
            .ifNull()
            .failWith(() -> new UnauthorizedException("User not found"));
    }

    private boolean validateUsername(final String username) {
        if (username.isEmpty()) {
            return false;
        }
        for (char c : username.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                continue;
            }
            if (c == '_') {
                continue;
            }
            return false;
        }
        return true;
    }

    private boolean validatePassword(final String password) {
        if (password.isEmpty()) {
            return false;
        }
        return true;
    }

    private String hashPassword(final String password) {
        return argon2.hash(
            ARGON2_ITERATIONS,
            ARGON2_MEMORY_KIB,
            ARGON2_PARALLELISM,
            password.toCharArray());
    }

    private boolean verifyPassword(final String hash, final String password) {
        return argon2.verify(hash, password.toCharArray());
    }
}
