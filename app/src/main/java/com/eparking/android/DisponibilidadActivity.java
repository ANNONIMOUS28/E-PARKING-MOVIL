package com.eparking.android;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

public class DisponibilidadActivity extends AppCompatActivity {

    private TextView tvResumenDisponibilidad;
    private TextView tvListaCupos;
    private BottomNavigationView bottomNavigation;

    private RequestQueue queue;

    private static final String URL =
            "http://192.168.1.4:8081/eparking/api/cupos";

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable actualizacionAutomatica = new Runnable() {
        @Override
        public void run() {
            cargarCupos();
            handler.postDelayed(this, 5000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_disponibilidad);

        queue = Volley.newRequestQueue(getApplicationContext());

        inicializarComponentes();
        configurarNavegacion();
    }

    private void inicializarComponentes() {

        tvResumenDisponibilidad =
                findViewById(R.id.tvResumenDisponibilidad);

        tvListaCupos =
                findViewById(R.id.tvListaCupos);

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        tvListaCupos.setMovementMethod(
                LinkMovementMethod.getInstance()
        );

        tvListaCupos.setLinksClickable(true);
        tvListaCupos.setFocusable(true);
        tvListaCupos.setHighlightColor(Color.TRANSPARENT);
    }

    private void configurarNavegacion() {

        NavegacionInferior.configurar(
                this,
                bottomNavigation,
                R.id.nav_cupos
        );
    }

    private void cargarCupos() {

        Log.d("EPARKING_API", "Consultando cupos: " + URL);

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                URL,
                null,

                response -> {

                    Log.d(
                            "EPARKING_API",
                            "Cupos recibidos: " + response
                    );

                    mostrarDisponibilidad(response);
                },

                error -> {

                    Log.e(
                            "EPARKING_API",
                            "Error consultando cupos",
                            error
                    );

                    tvResumenDisponibilidad.setText(
                            "No se pudo consultar la disponibilidad"
                    );

                    tvListaCupos.setText(
                            "Verifica la conexión con el servidor."
                    );
                }
        );

        queue.add(request);
    }

    private void mostrarDisponibilidad(JSONArray cupos) {

        int disponibles = 0;
        int ocupados = 0;

        SpannableStringBuilder texto =
                new SpannableStringBuilder();

        if (cupos.length() == 0) {

            tvResumenDisponibilidad.setText(
                    "No hay cupos registrados"
            );

            tvListaCupos.setText(
                    "Todavía no hay cupos para mostrar."
            );

            return;
        }

        for (int i = 0; i < cupos.length(); i++) {

            try {

                JSONObject cupo = cupos.getJSONObject(i);

                int id = cupo.getInt("id");

                String codigo =
                        cupo.getString("codigo").trim();

                String estado =
                        cupo.getString("estado").trim();

                boolean disponible =
                        estado.equalsIgnoreCase("DISPONIBLE");

                if (disponible) {
                    disponibles++;
                } else if (estado.equalsIgnoreCase("OCUPADO")) {
                    ocupados++;
                }

                int inicio = texto.length();

                texto.append("Cupo ").append(codigo);

                if (disponible) {
                    texto.append(" (Toca para reservar)");
                }

                int fin = texto.length();

                if (disponible) {

                    final String codigoSeleccionado = codigo;

                    texto.setSpan(
                            new ClickableSpan() {

                                @Override
                                public void onClick(View widget) {

                                    Log.d(
                                            "EPARKING_RESERVA",
                                            "Cupo seleccionado: " +
                                                    codigoSeleccionado
                                    );

                                    Toast.makeText(
                                            DisponibilidadActivity.this,
                                            "Cupo seleccionado: " +
                                                    codigoSeleccionado,
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    Intent intent = new Intent(
                                            DisponibilidadActivity.this,
                                            NuevaReservaActivity.class
                                    );

                                    intent.putExtra(
                                            "cupoSeleccionado",
                                            codigoSeleccionado
                                    );

                                    startActivity(intent);
                                }

                                @Override
                                public void updateDrawState(TextPaint ds) {

                                    super.updateDrawState(ds);

                                    ds.setColor(
                                            Color.parseColor("#1565C0")
                                    );

                                    ds.setUnderlineText(true);
                                }
                            },
                            inicio,
                            fin,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    );
                }

                texto.append("\nEstado: ")
                        .append(estado)
                        .append("\nIdentificador: ")
                        .append(String.valueOf(id))
                        .append("\n------------------------------\n\n");

            } catch (Exception e) {

                Log.e(
                        "EPARKING_API",
                        "Error leyendo cupo",
                        e
                );
            }
        }

        tvResumenDisponibilidad.setText(
                "Disponibles: " + disponibles +
                        "       Ocupados: " + ocupados
        );

        tvListaCupos.setText(
                texto,
                TextView.BufferType.SPANNABLE
        );
    }

    @Override
    protected void onResume() {

        super.onResume();

        handler.removeCallbacks(actualizacionAutomatica);

        cargarCupos();

        handler.postDelayed(
                actualizacionAutomatica,
                5000
        );
    }

    @Override
    protected void onPause() {

        super.onPause();

        handler.removeCallbacks(actualizacionAutomatica);
    }
}