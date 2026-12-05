package com.smartbooking.app.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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
import com.smartbooking.app.data.model.Reserva;
import com.smartbooking.app.data.model.ReservaRequest;
import com.smartbooking.app.data.repository.TokenManager;
import com.smartbooking.app.utils.ReservaValidator;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservaFormActivity extends AppCompatActivity {

    private TextInputLayout tilFecha, tilHoraInicio, tilHoraFin;
    private TextInputEditText etFecha, etHoraInicio, etHoraFin, etMotivo;
    private TextView tvError;
    private Button btnGuardar;
    private ProgressBar progress;

    private ApiService api;
    private TokenManager tokenManager;

    private Reserva reservaEditada;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva_form);

        // 1. Conectar las vistas
        tilFecha = findViewById(R.id.tilFecha);
        tilHoraInicio = findViewById(R.id.tilHoraInicio);
        tilHoraFin = findViewById(R.id.tilHoraFin);
        etFecha = findViewById(R.id.etFecha);
        etHoraInicio = findViewById(R.id.etHoraInicio);
        etHoraFin = findViewById(R.id.etHoraFin);
        etMotivo = findViewById(R.id.etMotivo);
        tvError = findViewById(R.id.tvError);
        btnGuardar = findViewById(R.id.btnGuardar);
        progress = findViewById(R.id.progress);

        // 2. Recién ahora, usarlas: modo alta o edición
        reservaEditada = (Reserva) getIntent().getSerializableExtra("reserva");
        if (reservaEditada != null) {
            setTitle(R.string.form_titulo_editar);
            etFecha.setText(reservaEditada.getFecha());
            etHoraInicio.setText(reservaEditada.getHoraInicio().substring(0, 5));
            etHoraFin.setText(reservaEditada.getHoraFin().substring(0, 5));
            etMotivo.setText(reservaEditada.getMotivo());
        } else {
            setTitle(R.string.form_titulo_nueva);
        }

        // 3. Dependencias y listeners
        api = ApiClient.getClient(this).create(ApiService.class);
        tokenManager = new TokenManager(this);

        etFecha.setOnClickListener(v -> elegirFecha());
        etHoraInicio.setOnClickListener(v -> elegirHora(etHoraInicio));
        etHoraFin.setOnClickListener(v -> elegirHora(etHoraFin));
        btnGuardar.setOnClickListener(v -> guardar());
    }

    private void elegirFecha() {
        Calendar hoy = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, anio, mes, dia) -> etFecha.setText(
                        String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia)),
                hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(hoy.getTimeInMillis());
        dialog.show();
    }

    private void elegirHora(TextInputEditText campo) {
        new TimePickerDialog(this,
                (view, hora, minuto) -> campo.setText(
                        String.format(Locale.US, "%02d:%02d", hora, minuto)),
                9, 0, true).show();
    }

    private String ahora() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
    }

    private void guardar() {
        // Bloque 1: limpiar errores anteriores
        tilFecha.setError(null);
        tilHoraInicio.setError(null);
        tilHoraFin.setError(null);
        tvError.setVisibility(View.GONE);

        // Bloque 2: leer los campos
        String fecha = etFecha.getText().toString();
        String horaInicio = etHoraInicio.getText().toString();
        String horaFin = etHoraFin.getText().toString();
        String motivo = etMotivo.getText().toString().trim();

        // Bloque 3: campos obligatorios
        if (fecha.isEmpty()) {
            tilFecha.setError("Elegí una fecha");
            return;
        }
        if (horaInicio.isEmpty()) {
            tilHoraInicio.setError("Elegí la hora de inicio");
            return;
        }
        if (horaFin.isEmpty()) {
            tilHoraFin.setError("Elegí la hora de fin");
            return;
        }

        // Bloque 4: reglas de negocio en el cliente (RN02 y RN03)
        String error = ReservaValidator.validar(fecha, horaInicio, horaFin, ahora());
        if (error != null) {
            mostrarError(error);
            return;
        }

        // Bloque 5: envío al servidor
        // Bloque 5: envío al servidor (alta o edición)
        setCargando(true);
        ReservaRequest request = new ReservaRequest(fecha, horaInicio, horaFin, motivo);
        Call<Reserva> llamada = (reservaEditada == null)
                ? api.crearReserva(request)
                : api.actualizarReserva(reservaEditada.getId(), request);

        llamada.enqueue(new Callback<Reserva>() {
            @Override
            public void onResponse(Call<Reserva> call, Response<Reserva> response) {
                setCargando(false);
                if (response.isSuccessful()) {
                    String mensaje = (reservaEditada == null)
                            ? "Reserva creada" : "Reserva actualizada";
                    Toast.makeText(ReservaFormActivity.this, mensaje, Toast.LENGTH_SHORT).show();
                    finish();
                } else if (response.code() == 400) {
                    mostrarErroresDelServidor(response);
                } else if (response.code() == 401) {
                    tokenManager.borrarTokens();
                    irALogin();
                } else if (response.code() == 404) {
                    mostrarError("Esta reserva no existe o no te pertenece.");
                } else {
                    mostrarError("Error del servidor. Intentá más tarde.");
                }
            }

            @Override
            public void onFailure(Call<Reserva> call, Throwable t) {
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
            mostrarError("Los datos de la reserva no son válidos.");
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

    private void irALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}