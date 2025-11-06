package no.ntnu.it1901.gr2510.kortkompis;

import no.ntnu.it1901.gr2510.kortkompis.models.ProblemResponse;

public final class ProblemResponseException extends Exception {

    /**
     * Response used to create the exception.
     */
    private ProblemResponse response;

    /**
     * Constructs a ProblemResponseException with the given response.
     * @param response the response
     */
    public ProblemResponseException(final ProblemResponse response) {
        super(response.detail());

        this.response = response;
    }

    /**
     * Get the response used to create this exception.
     * @return the response
     */
    public ProblemResponse getResponse() {
        return response;
    }
}
