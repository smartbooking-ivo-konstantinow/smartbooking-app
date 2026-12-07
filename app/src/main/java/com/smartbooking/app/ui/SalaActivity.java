package com.smartbooking.app.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.R;

public class SalaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sala);
        setTitle(R.string.sala_titulo);
    }
}