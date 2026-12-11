package com.smartbooking.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.smartbooking.app.R;
import com.smartbooking.app.data.api.ApiClient;
import com.smartbooking.app.data.api.ApiService;
import com.smartbooking.app.data.model.Usuario;
import com.smartbooking.app.data.model.UsuarioEstadoRequest;
import com.smartbooking.app.data.repository.TokenManager;
import com.smartbooking.app.data.model.UsuarioRolRequest;
import com.smartbooking.app.utils.ErroresApi;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsuariosActivity extends AppCompatActivity {

    private RecyclerView rvUsuarios;
    private ProgressBar progress;
    private TextView tvVacia;
    private View layoutError;

    private UsuariosAdapter adapter;
    private ApiService api;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuarios);
        setTitle(R.string.usuarios_titulo);

        rvUsuarios = findViewById(R.id.rvUsuarios);
        progress = findViewById(R.id.progress);
        tvVacia = findViewById(R.id.tvVacia);
        layoutError = findViewById(R.id.layoutError);
        Button btnReintentar = findViewById(R.id.btnReintentar);

        adapter = new UsuariosAdapter(this::confirmarCambio, this::confirmarCambioRol);
        rvUsuarios.setLayoutManager(new LinearLayoutManager(this));
        rvUsuarios.setAdapter(adapter);

        api = ApiClient.getClient(this).create(ApiService.class);
        tokenManager = new TokenManager(this);

        btnReintentar.setOnClickListener(v -> cargarUsuarios());
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarUsuarios();
    }

    private void cargarUsuarios() {
        mostrarSolo(progress);
        api.getUsuarios().enqueue(new Callback<List<Usuario>>() {
            @Override
            public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        mostrarSolo(tvVacia);
                    } else {
                        adapter.setUsuarios(response.body());
                        mostrarSolo(rvUsuarios);
                    }
                } else if (response.code() == 401) {
                    finalizarSesion();
                } else if (response.code() == 403) {
                    sinPermiso();
                } else {
                    mostrarSolo(layoutError);
                }
            }

            @Override
            public void onFailure(Call<List<Usuario>> call, Throwable t) {
                mostrarSolo(layoutError);
            }
        });
    }

    private void confirmarCambio(Usuario usuario) {
        boolean desactivar = usuario.isActive();
        String mensaje = desactivar
                ? "¿Querés desactivar la cuenta de " + usuario.getEmail()
                + "? No podrá iniciar sesión hasta que se reactive."
                : "¿Querés reactivar la cuenta de " + usuario.getEmail() + "?";

        new AlertDialog.Builder(this)
                .setTitle(desactivar ? "Desactivar usuario" : "Activar usuario")
                .setMessage(mensaje)
                .setPositiveButton(desactivar ? "Desactivar" : "Activar",
                        (dialogo, boton) -> cambiarEstado(usuario, !desactivar))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cambiarEstado(Usuario usuario, boolean nuevoEstado) {
        mostrarSolo(progress);
        api.cambiarEstadoUsuario(usuario.getId(), new UsuarioEstadoRequest(nuevoEstado))
                .enqueue(new Callback<Usuario>() {
                    @Override
                    public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(UsuariosActivity.this,
                                    nuevoEstado ? "Usuario activado" : "Usuario desactivado",
                                    Toast.LENGTH_SHORT).show();
                        } else if (response.code() == 400) {
                            Toast.makeText(UsuariosActivity.this,
                                    mensajeDelServidor(response), Toast.LENGTH_LONG).show();
                        } else if (response.code() == 401) {
                            finalizarSesion();
                            return;
                        } else if (response.code() == 403) {
                            sinPermiso();
                            return;
                        } else {
                            Toast.makeText(UsuariosActivity.this,
                                    "Error del servidor. Intentá más tarde.",
                                    Toast.LENGTH_LONG).show();
                        }
                        cargarUsuarios();
                    }

                    @Override
                    public void onFailure(Call<Usuario> call, Throwable t) {
                        Toast.makeText(UsuariosActivity.this,
                                "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
                        cargarUsuarios();
                    }
                });
    }

    private void confirmarCambioRol(Usuario usuario) {
        boolean esAdmin = usuario.esAdmin();
        String nuevoRol = esAdmin ? "USUARIO" : "ADMIN";
        String mensaje = esAdmin
                ? "¿Querés quitarle el rol de administrador a " + usuario.getEmail()
                + "? Ya no podrá gestionar usuarios ni ver las reservas de otros."
                : "¿Querés convertir en administrador a " + usuario.getEmail()
                + "? Podrá gestionar usuarios y todas las reservas.";

        new AlertDialog.Builder(this)
                .setTitle("Cambiar rol")
                .setMessage(mensaje)
                .setPositiveButton("Confirmar", (dialogo, boton) -> cambiarRol(usuario, nuevoRol))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cambiarRol(Usuario usuario, String nuevoRol) {
        mostrarSolo(progress);
        api.cambiarRolUsuario(usuario.getId(), new UsuarioRolRequest(nuevoRol))
                .enqueue(new Callback<Usuario>() {
                    @Override
                    public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(UsuariosActivity.this,
                                    "ADMIN".equals(nuevoRol)
                                            ? "Ahora es administrador"
                                            : "Ahora es usuario",
                                    Toast.LENGTH_SHORT).show();
                        } else if (response.code() == 401) {
                            finalizarSesion();
                            return;
                        } else if (response.code() == 403) {
                            sinPermiso();
                            return;
                        } else {
                            // 400: por ejemplo, el admin intenta quitarse su propio rol
                            Toast.makeText(UsuariosActivity.this,
                                    ErroresApi.primerMensaje(response, "No se pudo cambiar el rol."),
                                    Toast.LENGTH_LONG).show();
                        }
                        cargarUsuarios();
                    }

                    @Override
                    public void onFailure(Call<Usuario> call, Throwable t) {
                        Toast.makeText(UsuariosActivity.this,
                                "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
                        cargarUsuarios();
                    }
                });
    }
    private String mensajeDelServidor(Response<?> response) {
        try {
            Type tipo = new TypeToken<Map<String, List<String>>>() {}.getType();
            Map<String, List<String>> errores =
                    new Gson().fromJson(response.errorBody().string(), tipo);
            return errores.values().iterator().next().get(0);
        } catch (Exception e) {
            return "No se pudo realizar el cambio.";
        }
    }

    private void sinPermiso() {
        Toast.makeText(this, "No tenés permisos para acceder a esta sección.",
                Toast.LENGTH_LONG).show();
        finish();
    }

    private void mostrarSolo(View visible) {
        rvUsuarios.setVisibility(visible == rvUsuarios ? View.VISIBLE : View.GONE);
        progress.setVisibility(visible == progress ? View.VISIBLE : View.GONE);
        tvVacia.setVisibility(visible == tvVacia ? View.VISIBLE : View.GONE);
        layoutError.setVisibility(visible == layoutError ? View.VISIBLE : View.GONE);
    }

    private void finalizarSesion() {
        tokenManager.borrarTokens();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}