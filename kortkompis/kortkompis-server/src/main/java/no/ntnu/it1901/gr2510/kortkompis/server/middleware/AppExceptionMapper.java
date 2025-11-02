package no.ntnu.it1901.gr2510.kortkompis.server.middleware;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import no.ntnu.it1901.gr2510.kortkompis.models.ProblemResponse;
import org.hibernate.exception.ConstraintViolationException;

/**
 * A middleware component that maps exceptions to standardized problem
 * responses with the {@link ProblemResponse} model.
 */
@Provider
public class AppExceptionMapper implements ExceptionMapper<Exception> {
    /**
     * Maps an exception to a standardized problem response.
     *
     * @param e the exception to map
     * @return a {@link Response} containing the problem details
     */
    @Override
    public Response toResponse(final Exception e) {
        var status = switch (e) {
            case WebApplicationException ex ->
                Response.Status.fromStatusCode(ex.getResponse().getStatus());
            case ConstraintViolationException ignored ->
                Response.Status.CONFLICT;
            default -> Response.Status.INTERNAL_SERVER_ERROR;
        };
        var detail = switch (e) {
            case WebApplicationException ex -> ex.getMessage();
            case ConstraintViolationException ignored -> "Duplicate or invalid "
                + "data";
            default -> "An unexpected error occurred.";
        };

        return Response.status(status)
            .entity(new ProblemResponse(
                "about:blank",
                status.getStatusCode(),
                status.getReasonPhrase(),
                detail
            ))
            .type(ProblemResponse.MEDIA_TYPE)
            .build();
    }
}
