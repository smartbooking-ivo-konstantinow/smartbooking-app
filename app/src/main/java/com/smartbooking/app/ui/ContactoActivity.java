package com.smartbooking.app.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.R;

public class ContactoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacto);
        setTitle(R.string.contacto_titulo);

        Button btnTelefono = findViewById(R.id.btnTelefono);
        Button btnEmail = findViewById(R.id.btnEmail);
        Button btnUbicacion = findViewById(R.id.btnUbicacion);

        btnTelefono.setOnClickListener(v -> llamar());
        btnEmail.setOnClickListener(v -> escribirEmail());
        btnUbicacion.setOnClickListener(v -> verUbicacion());
    }

    private void llamar() {
        Uri numero = Uri.parse("tel:" + getString(R.string.contacto_telefono_numero));
        abrir(new Intent(Intent.ACTION_DIAL, numero));
    }

    private void escribirEmail() {
        Uri destino = Uri.parse("mailto:" + getString(R.string.contacto_email_direccion));
        Intent intent = new Intent(Intent.ACTION_SENDTO, destino);
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contacto_email_asunto));
        abrir(intent);
    }

    private void verUbicacion() {
        Uri mapa = Uri.parse("geo:0,0?q=" + Uri.encode(getString(R.string.contacto_direccion)));
        abrir(new Intent(Intent.ACTION_VIEW, mapa));
    }

    private void abrir(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.contacto_sin_app, Toast.LENGTH_LONG).show();
        }
    }
}