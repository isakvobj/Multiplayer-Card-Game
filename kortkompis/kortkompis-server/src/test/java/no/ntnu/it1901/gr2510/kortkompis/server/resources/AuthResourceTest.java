package no.ntnu.it1901.gr2510.kortkompis.server.resources;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthRegisterRequest;
import no.ntnu.it1901.gr2510.kortkompis.server.persistence.entities.UserEntity;
import no.ntnu.it1901.gr2510.kortkompis.server.services.AuthService;
import no.ntnu.it1901.gr2510.kortkompis.server.services.TokenService;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@QuarkusTest
class AuthResourceTest {
    /**
     * Injected resource to ensure bean initialization under test.
     */
    @Inject
    AuthResource resource;

    /**
     * Mocked authentication service.
     */
    @InjectMock
    AuthService authService;

    /**
     * Mocked token service.
     */
    @InjectMock
    TokenService tokenService;

    @Test
    void login_success_returnsToken() {
        var user = new UserEntity();
        user.setUsername("alice");

        when(authService.login("alice", "pw"))
            .thenReturn(Uni.createFrom().item(user));
        when(tokenService.issueAccessToken(user))
            .thenReturn("token-123");

        given()
            .contentType(ContentType.JSON)
            .body("{\"username\":\"alice\",\"password\":\"pw\"}")
            .when()
            .post("/auth/login")
            .then()
            .statusCode(Response.Status.OK.getStatusCode())
            .contentType(ContentType.JSON)
            .body("accessToken", is("token-123"));

        verify(authService).login("alice", "pw");
        verify(tokenService).issueAccessToken(user);
    }

    @Test
    void login_failure_returnsBadRequest() {
        when(authService.login("bob", "bad"))
            .thenReturn(Uni.createFrom().failure(
                new BadRequestException("Invalid username")
            ));

        given()
            .contentType(ContentType.JSON)
            .body("{\"username\":\"bob\",\"password\":\"bad\"}")
            .when()
            .post("/auth/login")
            .then()
            .statusCode(Response.Status.BAD_REQUEST.getStatusCode())
            .body(anything());

        verify(authService).login("bob", "bad");
        verifyNoInteractions(tokenService);
    }

    @Test
    void register_success_returnsToken() {
        var user = new UserEntity();
        user.setUsername("newuser");

        when(authService.newUser("newuser", "pw", "pw"))
            .thenReturn(Uni.createFrom().item(user));
        when(tokenService.issueAccessToken(user))
            .thenReturn("token-abc");

        given()
            .contentType(ContentType.JSON)
            .body("{\"username\":\"newuser\",\"password\":\"pw\","
                + "\"confirmPassword\":\"pw\"}")
            .when()
            .post("/auth/register")
            .then()
            .statusCode(Response.Status.CREATED.getStatusCode())
            .contentType(ContentType.JSON)
            .body("accessToken", is("token-abc"));

        verify(authService).newUser("newuser", "pw", "pw");
        verify(tokenService).issueAccessToken(user);
    }

    @Test
    void register_failure_returnsBadRequest() {
        when(authService.newUser("bad_user", "pw", "pw"))
            .thenReturn(Uni.createFrom().failure(
                new BadRequestException("Invalid username")
            ));

        given()
            .contentType(ContentType.JSON)
            .body("{\"username\":\"bad_user\",\"password\":\"pw\","
                + "\"confirmPassword\":\"pw\"}")
            .when()
            .post("/auth/register")
            .then()
            .statusCode(Response.Status.BAD_REQUEST.getStatusCode())
            .body(anything());

        verify(authService).newUser("bad_user", "pw", "pw");
        verifyNoInteractions(tokenService);
    }

    @Test
    void register_constraintViolation_returnsBadRequest() {
        when(authService.newUser("bad_user", "pw", "pw"))
            .thenReturn(Uni.createFrom().failure(
                new ConstraintViolationException("dummy", null, "dummy")
            ));

        given()
            .contentType(ContentType.JSON)
            .body(
                new AuthRegisterRequest("bad_user", "pw", "pw")
            )
            .when()
            .post("/auth/register")
            .then()
            .statusCode(Response.Status.CONFLICT.getStatusCode())
            .body(anything());

        verify(authService).newUser("bad_user", "pw", "pw");
        verifyNoInteractions(tokenService);
    }
}
