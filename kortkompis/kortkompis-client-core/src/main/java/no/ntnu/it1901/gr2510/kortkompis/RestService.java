package no.ntnu.it1901.gr2510.kortkompis;

import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthLoginRequest;
import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthRegisterRequest;
import no.ntnu.it1901.gr2510.kortkompis.models.auth.AuthResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;


/**
 * Retrofit interface.
 */
public interface RestService {
    /** Performs login request.
     * @param request the login request
     * @return authentication response call
    */
    @POST("/auth/login")
    Call<AuthResponse> login(@Body AuthLoginRequest request);

    /** Performs registration request.
     * @param request the registration request
     * @return authentication response call
    */
    @POST("/auth/register")
    Call<AuthResponse> register(@Body AuthRegisterRequest request);
}
