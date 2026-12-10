package com.smartbooking.app.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Map;

import retrofit2.Response;

public final class ErroresApi {

    private ErroresApi() {
        // Clase de utilidad: no se instancia
    }

    // Devuelve el primer mensaje de error que envió el backend.
    // Soporta los dos formatos de DRF: {"detail": "..."} y {"campo": ["..."]}.
    public static String primerMensaje(Response<?> response, String porDefecto) {
        try {
            if (response.errorBody() == null) {
                return porDefecto;
            }
            JsonObject json = JsonParser.parseString(response.errorBody().string()).getAsJsonObject();
            for (Map.Entry<String, JsonElement> campo : json.entrySet()) {
                JsonElement valor = campo.getValue();
                if (valor.isJsonArray() && valor.getAsJsonArray().size() > 0) {
                    return valor.getAsJsonArray().get(0).getAsString();
                }
                if (valor.isJsonPrimitive()) {
                    return valor.getAsString();
                }
            }
        } catch (Exception e) {
            // Cuerpo vacío o que no es JSON (por ejemplo, una página de error 500)
        }
        return porDefecto;
    }
}