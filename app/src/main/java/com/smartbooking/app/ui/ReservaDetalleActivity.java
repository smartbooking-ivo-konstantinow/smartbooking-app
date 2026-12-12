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

import com.smartbooking.app.R;
import com.smartbooking.app.data.api.ApiClient;
import com.smartbooking.app.data.api.ApiService;
import com.smartbooking.app.data.model.Reserva;
import com.smartbooking.app.data.repository.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservaDetalleActivity extends AppCompatActivity {

    private Reserva reserva;
    private Button btnCancelar;
    private ProgressBar progress;

    private ApiService api;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva_detalle);

        reserva = (Reserva) getIntent().getSerializableExtra("reserva");

        TextView tvFecha = findViewById(R.id.tvFecha);
        TextView tvHorario = findViewById(R.id.tvHorario);
        TextView tvMotivo = findViewById(R.id.tvMotivo);
        btnCancelar = findViewById(R.id.btnCancelar);
        progress = findViewById(R.id.progress);

        tvFecha.setText(getString(R.string.detalle_fecha, reserva.getFecha()));
        tvHorario.setText(getString(R.string.detalle_horario,
                reserva.getHoraInicio().substring(0, 5),
                reserva.getHoraFin().substring(0, 5)));
        String motivo = reserva.getMotivo().isEmpty()
                ? getString(R.string.detalle_sin_motivo)
                : reserva.getMotivo();
        tvMotivo.setText(getString(R.string.detalle_motivo, motivo));

        api = ApiClient.getClient(this).create(ApiService.class);
        tokenManager = new TokenManager(this);

        btnCancelar.setOnClickListener(v -> confirmarCancelacion());

        Button btnEditar = findViewById(R.id.btnEditar);
        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReservaFormActivity.class);
            intent.putExtra("reserva", reserva);
            startActivity(intent);
            finish();
        });
    }

    private void confirmarCancelacion() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.detalle_confirmar_titulo)
                .setMessage(R.string.detalle_confirmar_mensaje)
                .setPositiveButton(R.string.detalle_confirmar_si, (dialogo, boton) -> cancelarReserva())
                .setNegativeButton(R.string.detalle_confirmar_no, null)
                .show();
    }

    private void cancelarReserva() {
        progress.setVisibility(View.VISIBLE);
        btnCancelar.setEnabled(false);

        api.eliminarReserva(reserva.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progress.setVisibility(View.GONE);
                btnCancelar.setEnabled(true);
                if (response.code() == 204) {
                    Toast.makeText(ReservaDetalleActivity.this,
                            "Reserva cancelada.", Toast.LENGTH_LONG).show();
                    finish();
                } else if (response.code() == 401) {
                    tokenManager.borrarTokens();
                    irALogin();
                } else if (response.code() == 404) {
                    Toast.makeText(ReservaDetalleActivity.this,
                            "Esta reserva no existe o no te pertenece.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(ReservaDetalleActivity.this,
                            "Error del servidor. Intentá más tarde.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progress.setVisibility(View.GONE);
                btnCancelar.setEnabled(true);
                Toast.makeText(ReservaDetalleActivity.this,
                        "No se pudo conectar con el servidor.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void irALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}