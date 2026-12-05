package com.eparking.android;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class PerfilActivity extends AppCompatActivity {

    private TextView tvNombrePerfil;
    private TextView tvCorreoPerfil;
    private TextView tvRolPerfil;

    private MaterialButton btnCerrarSesionPerfil;

    private BottomNavigationView bottomNavigation;

    private SharedPreferences preferencias;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        preferencias = getSharedPreferences(
                "EPARKING_SESSION",
                MODE_PRIVATE
        );

        inicializarComponentes();
        mostrarInformacionUsuario();
        configurarEventos();
    }

    private void inicializarComponentes() {

        tvNombrePerfil = findViewById(R.id.tvNombrePerfil);
        tvCorreoPerfil = findViewById(R.id.tvCorreoPerfil);
        tvRolPerfil = findViewById(R.id.tvRolPerfil);

        btnCerrarSesionPerfil =
                findViewById(R.id.btnCerrarSesionPerfil);

        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void mostrarInformacionUsuario() {

        String nombre = preferencias.getString(
                "nombre",
                "Usuario"
        );

        String correo = preferencias.getString(
                "correo",
                "No disponible"
        );

        String rol = preferencias.getString(
                "rol",
                "No especificado"
        );

        tvNombrePerfil.setText(nombre);
        tvCorreoPerfil.setText(correo);
        tvRolPerfil.setText(rol);
    }

    private void configurarEventos() {

        btnCerrarSesionPerfil.setOnClickListener(v ->
                SesionManager.confirmarCierreSesion(this)
        );

        NavegacionInferior.configurar(
                this,
                bottomNavigation,
                R.id.nav_perfil
        );
    }
}