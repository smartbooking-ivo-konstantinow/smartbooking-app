package com.smartbooking.app.ui;

import android.app.Activity;
import android.content.Intent;

import com.smartbooking.app.data.api.ApiService;
import com.smartbooking.app.data.model.LogoutRequest;
import com.smartbooking.app.data.repository.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class Sesion {

    private Sesion() {
        // Clase de utilidad: no se instancia
    }

    // Anula el refresh en el servidor y, pase lo que pase, cierra la sesión local
    public static void cerrar(Activity activity, ApiService api, TokenManager tokenManager) {
        String refresh = tokenManager.getRefresh();
        if (refresh == null) {
            finalizarLocal(activity, tokenManager);
            return;
        }

        api.logout(new LogoutRequest(refresh)).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                finalizarLocal(activity, tokenManager);
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                finalizarLocal(activity, tokenManager);
            }
        });
    }

    // Borra los tokens del dispositivo y vuelve al login, vaciando la pila de pantallas
    public static void finalizarLocal(Activity activity, TokenManager tokenManager) {
        tokenManager.borrarTokens();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
    }
}