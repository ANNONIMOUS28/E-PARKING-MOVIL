package com.eparking.android;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class MenuActivity extends AppCompatActivity {

    private MaterialCardView btnVehiculos;
    private MaterialCardView btnDisponibilidad;
    private MaterialCardView btnReservas;
    private MaterialCardView btnPagos;
    private MaterialCardView btnHistorial;

    private BottomNavigationView bottomNavigation;

    private TextView tvBienvenida;

    private SharedPreferences preferencias;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        preferencias = getSharedPreferences(
                "EPARKING_SESSION",
                MODE_PRIVATE
        );

        inicializarComponentes();
        mostrarUsuario();
        configurarNavegacion();
    }

    private void inicializarComponentes() {

        tvBienvenida = findViewById(R.id.tvBienvenida);

        btnVehiculos = findViewById(R.id.btnVehiculos);
        btnDisponibilidad = findViewById(R.id.btnDisponibilidad);
        btnReservas = findViewById(R.id.btnReservas);
        btnPagos = findViewById(R.id.btnPagos);
        btnHistorial = findViewById(R.id.btnHistorial);

        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void mostrarUsuario() {

        String nombre = preferencias.getString(
                "nombre",
                "Usuario"
        );

        if (nombre == null || nombre.trim().isEmpty()) {
            nombre = "Usuario";
        }

        tvBienvenida.setText(nombre);
    }

    private void configurarNavegacion() {

        btnDisponibilidad.setOnClickListener(v ->
                abrirPantalla(DisponibilidadActivity.class)
        );

        btnReservas.setOnClickListener(v ->
                abrirPantalla(ReservasActivity.class)
        );

        btnVehiculos.setOnClickListener(v ->
                abrirPantalla(VehiculosActivity.class)
        );

        btnPagos.setOnClickListener(v ->
                abrirPantalla(PagosActivity.class)
        );

        btnHistorial.setOnClickListener(v ->
                abrirPantalla(HistorialActivity.class)
        );

        NavegacionInferior.configurar(
                this,
                bottomNavigation,
                R.id.nav_inicio
        );
    }

    private void abrirPantalla(Class<?> pantalla) {

        Intent intent = new Intent(this, pantalla);
        startActivity(intent);
    }
}
