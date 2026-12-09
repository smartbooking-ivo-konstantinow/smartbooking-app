package com.smartbooking.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.smartbooking.app.R;
import com.smartbooking.app.data.api.ApiClient;
import com.smartbooking.app.data.api.ApiService;
import com.smartbooking.app.data.model.PerfilRequest;
import com.smartbooking.app.data.model.PerfilResponse;
import com.smartbooking.app.data.repository.TokenManager;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilActivity extends AppCompatActivity {

    private TextView tvEmail, tvRol, tvError;
    private TextInputLayout tilNombre, tilApellido;
    private TextInputEditText etNombre, etApellido;
    private Button btnGuardar;
    private ProgressBar progress;

    private ApiService api;
    private TokenManager tokenManager;

    private Button btnCerrarSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);
        setTitle(R.string.perfil_titulo);

        tvEmail = findViewById(R.id.tvEmail);
        tvRol = findViewById(R.id.tvRol);
        tvError = findViewById(R.id.tvError);
        tilNombre = findViewById(R.id.tilNombre);
        tilApellido = findViewById(R.id.tilApellido);
        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        progress = findViewById(R.id.progress);

        api = ApiClient.getClient(this).create(ApiService.class);
        tokenManager = new TokenManager(this);

        btnGuardar.setOnClickListener(v -> guardar());
        btnCerrarSesion.setOnClickListener(v -> {
            btnCerrarSesion.setEnabled(false);
            Sesion.cerrar(this, api, tokenManager);
        });

        cargarPerfil();
    }

    private void cargarPerfil() {
        setCargando(true);
        api.getPerfil().enqueue(new Callback<PerfilResponse>() {
            @Override
            public void onResponse(Call<PerfilResponse> call, Response<PerfilResponse> response) {
                setCargando(false);
                if (response.isSuccessful() && response.body() != null) {
                    mostrarPerfil(response.body());
                } else if (response.code() == 401) {
                    finalizarSesion();
                } else {
                    mostrarError("Error del servidor. Intentá más tarde.");
                }
            }

            @Override
            public void onFailure(Call<PerfilResponse> call, Throwable t) {
                setCargando(false);
                mostrarError("No se pudo conectar con el servidor");
            }
        });
    }

    private void mostrarPerfil(PerfilResponse perfil) {
        tvEmail.setText(perfil.getEmail());
        tvRol.setText("ADMIN".equals(perfil.getRol()) ? "Administrador" : "Usuario");
        etNombre.setText(perfil.getFirstName());
        etApellido.setText(perfil.getLastName());
    }

    private void guardar() {
        tilNombre.setError(null);
        tilApellido.setError(null);
        tvError.setVisibility(View.GONE);

        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();

        if (nombre.isEmpty()) {
            tilNombre.setError("Ingresá tu nombre");
            return;
        }
        if (apellido.isEmpty()) {
            tilApellido.setError("Ingresá tu apellido");
            return;
        }

        setCargando(true);
        api.actualizarPerfil(new PerfilRequest(nombre, apellido))
                .enqueue(new Callback<PerfilResponse>() {
                    @Override
                    public void onResponse(Call<PerfilResponse> call, Response<PerfilResponse> response) {
                        setCargando(false);
                        if (response.isSuccessful()) {
                            Toast.makeText(PerfilActivity.this,
                                    "Perfil actualizado", Toast.LENGTH_SHORT).show();
                            finish();
                        } else if (response.code() == 400) {
                            mostrarErroresDelServidor(response);
                        } else if (response.code() == 401) {
                            finalizarSesion();
                        } else {
                            mostrarError("Error del servidor. Intentá más tarde.");
                        }
                    }

                    @Override
                    public void onFailure(Call<PerfilResponse> call, Throwable t) {
                        setCargando(false);
                        mostrarError("No se pudo conectar con el servidor");
                    }
                });
    }

    private void mostrarErroresDelServidor(Response<?> response) {
        try {
            Type tipo = new TypeToken<Map<String, List<String>>>() {}.getType();
            Map<String, List<String>> errores =
                    new Gson().fromJson(response.errorBody().string(), tipo);
            mostrarError(errores.values().iterator().next().get(0));
        } catch (Exception e) {
            mostrarError("Los datos ingresados no son válidos.");
        }
    }

    private void mostrarError(String mensaje) {
        tvError.setText(mensaje);
        tvError.setVisibility(View.VISIBLE);
    }

    private void setCargando(boolean cargando) {
        progress.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnGuardar.setEnabled(!cargando);
    }

    private void finalizarSesion() {
        tokenManager.borrarTokens();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}