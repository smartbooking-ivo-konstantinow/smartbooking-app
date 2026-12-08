package com.smartbooking.app.data.api;

import com.smartbooking.app.data.model.LoginResponse;
import com.smartbooking.app.data.model.RefreshRequest;
import com.smartbooking.app.data.repository.TokenManager;

import java.io.IOException;

import okhttp3.Authenticator;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;

public class TokenAuthenticator implements Authenticator {

    private final TokenManager tokenManager;

    public TokenAuthenticator(TokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    @Override
    public synchronized Request authenticate(Route route, Response response) throws IOException {
        // 1. Si esta petición ya fue un reintento, no insistir (evita bucles)
        if (response.priorResponse() != null) {
            return null;
        }

        // 2. Si el 401 vino del login o del propio refresh, no hay nada que renovar
        String ruta = response.request().url().encodedPath();
        if (ruta.endsWith("auth/login/") || ruta.endsWith("auth/refresh/")) {
            return null;
        }

        // 3. Si otra petición ya renovó el token mientras esta esperaba, reintentar con el nuevo
        String accessActual = tokenManager.getAccess();
        String accessUsado = response.request().header("Authorization");
        if (accessActual != null && !("Bearer " + accessActual).equals(accessUsado)) {
            return conToken(response.request(), accessActual);
        }

        // 4. Pedir un access nuevo con el refresh
        String refresh = tokenManager.getRefresh();
        if (refresh == null) {
            return null;
        }

        retrofit2.Response<LoginResponse> renovacion = ApiClient.getServicioSinAuth()
                .refresh(new RefreshRequest(refresh))
                .execute();

        if (!renovacion.isSuccessful() || renovacion.body() == null) {
            tokenManager.borrarTokens();
            return null;
        }

        // 5. Guardar el access nuevo y el refresh rotado, y reintentar la petición original
        LoginResponse tokens = renovacion.body();
        tokenManager.guardarTokens(tokens.getAccess(), tokens.getRefresh());
        return conToken(response.request(), tokens.getAccess());
    }

    private Request conToken(Request original, String access) {
        return original.newBuilder()
                .header("Authorization", "Bearer " + access)
                .build();
    }
}