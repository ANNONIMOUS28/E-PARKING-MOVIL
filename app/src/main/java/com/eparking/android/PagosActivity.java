package com.eparking.android;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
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

import java.text.NumberFormat;
import java.util.Locale;

public class PagosActivity extends AppCompatActivity {

    private TextView tvListaPagos;
    private TextView tvCantidadPagos;
    private TextView tvTotalPagos;

    private LinearLayout contenedorPagos;

    private BottomNavigationView bottomNavigation;

    private RequestQueue queue;

    private int usuarioId;

    private static final String URL_BASE =
            "http://192.168.1.4:8081/eparking/api/pagos";

    private static final String TAG = "EPARKING_PAGOS";

    private final NumberFormat formatoMoneda =
            NumberFormat.getCurrencyInstance(
                    new Locale("es", "CO")
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pagos);

        // Inicializar componentes
        tvListaPagos = findViewById(R.id.tvListaPagos);
        tvCantidadPagos = findViewById(R.id.tvCantidadPagos);
        tvTotalPagos = findViewById(R.id.tvTotalPagos);

        contenedorPagos = findViewById(R.id.contenedorPagos);

        Button btnRegistrarPago =
                findViewById(R.id.btnRegistrarPago);

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        // Obtener sesión del usuario
        SharedPreferences preferences = getSharedPreferences(
                "EPARKING_SESSION",
                MODE_PRIVATE
        );

        usuarioId = preferences.getInt(
                "usuarioId",
                -1
        );

        // Crear cola de solicitudes
        queue = Volley.newRequestQueue(
                getApplicationContext()
        );

        // Configurar menú inferior existente
        NavegacionInferior.configurar(
                this,
                bottomNavigation,
                R.id.nav_inicio
        );

        // Abrir formulario de registro de pago
        btnRegistrarPago.setOnClickListener(v -> {

            Intent intent = new Intent(
                    PagosActivity.this,
                    RegistrarPagoActivity.class
            );

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPagos();
    }

    // CONSULTAR PAGOS DEL USUARIO
    private void cargarPagos() {

        if (usuarioId <= 0) {

            tvListaPagos.setVisibility(View.VISIBLE);

            tvListaPagos.setText(
                    "No se encontró una sesión de usuario válida."
            );

            tvCantidadPagos.setText("0");
            tvTotalPagos.setText(formatoMoneda.format(0));

            contenedorPagos.removeAllViews();

            return;
        }

        String urlUsuario =
                URL_BASE + "?usuarioId=" + usuarioId;

        tvListaPagos.setVisibility(View.VISIBLE);
        tvListaPagos.setText("Cargando historial de pagos...");

        contenedorPagos.removeAllViews();

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                urlUsuario,
                null,

                this::mostrarPagos,

                error -> {

                    Log.e(
                            TAG,
                            "Error consultando pagos",
                            error
                    );

                    tvCantidadPagos.setText("0");
                    tvTotalPagos.setText(formatoMoneda.format(0));

                    tvListaPagos.setVisibility(View.VISIBLE);

                    tvListaPagos.setText(
                            "No se pudieron cargar los pagos. " +
                                    "Verifica la conexión con el servidor."
                    );

                    Toast.makeText(
                            this,
                            "Error al consultar los pagos.",
                            Toast.LENGTH_LONG
                    ).show();
                }
        );

        request.setShouldCache(false);
        request.setTag(TAG);

        queue.add(request);
    }

    // MOSTRAR HISTORIAL Y RESUMEN
    private void mostrarPagos(JSONArray pagos) {

        contenedorPagos.removeAllViews();

        if (pagos.length() == 0) {

            tvCantidadPagos.setText("0");
            tvTotalPagos.setText(formatoMoneda.format(0));

            tvListaPagos.setVisibility(View.VISIBLE);

            tvListaPagos.setText(
                    "Todavía no tienes pagos registrados.\n\n" +
                            "Cuando registres el pago de una reserva, " +
                            "aparecerá aquí."
            );

            return;
        }

        tvListaPagos.setVisibility(View.GONE);

        double totalGeneral = 0;

        for (int i = 0; i < pagos.length(); i++) {

            try {

                JSONObject pago = pagos.getJSONObject(i);

                int id = pago.optInt("id", 0);

                int reservaId = pago.optInt(
                        "reservaId",
                        0
                );

                String metodoPago = pago.optString(
                        "metodoPago",
                        "No disponible"
                );

                double total = pago.optDouble(
                        "total",
                        0
                );

                String estado = pago.optString(
                        "estado",
                        "Sin estado"
                );

                String fechaPago = pago.optString(
                        "fechaPago",
                        "No disponible"
                );

                totalGeneral += total;

                crearTarjetaPago(
                        id,
                        reservaId,
                        metodoPago,
                        total,
                        estado,
                        fechaPago
                );

            } catch (Exception e) {

                Log.e(
                        TAG,
                        "Error leyendo un pago",
                        e
                );
            }
        }

        tvCantidadPagos.setText(
                String.valueOf(pagos.length())
        );

        tvTotalPagos.setText(
                formatoMoneda.format(totalGeneral)
        );
    }

    // CREAR TARJETA INDIVIDUAL
    private void crearTarjetaPago(
            int id,
            int reservaId,
            String metodoPago,
            double total,
            String estado,
            String fechaPago
    ) {

        LinearLayout tarjeta = new LinearLayout(this);

        tarjeta.setOrientation(LinearLayout.VERTICAL);

        tarjeta.setPadding(
                dp(18),
                dp(16),
                dp(18),
                dp(16)
        );

        tarjeta.setBackground(
                crearFondo("#FFFFFF", 14)
        );

        tarjeta.setElevation(dp(3));

        LinearLayout.LayoutParams parametrosTarjeta =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametrosTarjeta.setMargins(
                0,
                0,
                0,
                dp(16)
        );

        tarjeta.setLayoutParams(parametrosTarjeta);

        // ENCABEZADO
        LinearLayout encabezado = new LinearLayout(this);

        encabezado.setOrientation(LinearLayout.HORIZONTAL);

        encabezado.setGravity(
                Gravity.CENTER_VERTICAL
        );

        TextView titulo = crearTexto(
                "PAGO #" + id,
                16,
                "#1E3A5F",
                true
        );

        encabezado.addView(
                titulo,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView estadoTexto = crearTexto(
                estado,
                11,
                "#176B45",
                true
        );

        estadoTexto.setPadding(
                dp(10),
                dp(6),
                dp(10),
                dp(6)
        );

        estadoTexto.setBackground(
                crearFondo("#E4F4EB", 20)
        );

        encabezado.addView(estadoTexto);

        tarjeta.addView(encabezado);

        agregarSeparador(tarjeta);

        // INFORMACIÓN DEL PAGO
        agregarDato(
                tarjeta,
                "Reserva",
                "#" + reservaId
        );

        agregarDato(
                tarjeta,
                "Método de pago",
                metodoPago
        );

        agregarDato(
                tarjeta,
                "Fecha de pago",
                fechaPago
        );

        agregarSeparador(tarjeta);

        // TOTAL
        TextView etiquetaTotal = crearTexto(
                "Total registrado",
                13,
                "#687386",
                false
        );

        etiquetaTotal.setPadding(
                0,
                dp(8),
                0,
                dp(4)
        );

        tarjeta.addView(etiquetaTotal);

        TextView valorTotal = crearTexto(
                formatoMoneda.format(total),
                22,
                "#176B45",
                true
        );

        tarjeta.addView(valorTotal);

        contenedorPagos.addView(tarjeta);
    }

    // AGREGAR DATO A LA TARJETA
    private void agregarDato(
            LinearLayout tarjeta,
            String etiqueta,
            String valor
    ) {

        LinearLayout fila = new LinearLayout(this);

        fila.setOrientation(LinearLayout.HORIZONTAL);

        fila.setGravity(
                Gravity.CENTER_VERTICAL
        );

        fila.setPadding(
                0,
                dp(7),
                0,
                dp(7)
        );

        TextView textoEtiqueta = crearTexto(
                etiqueta,
                13,
                "#687386",
                false
        );

        fila.addView(
                textoEtiqueta,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView textoValor = crearTexto(
                valor,
                13,
                "#26354D",
                true
        );

        textoValor.setGravity(Gravity.END);

        fila.addView(
                textoValor,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        tarjeta.addView(fila);
    }

    // CREAR TEXTO
    private TextView crearTexto(
            String contenido,
            int tamano,
            String color,
            boolean negrita
    ) {

        TextView texto = new TextView(this);

        texto.setText(contenido);
        texto.setTextSize(tamano);
        texto.setTextColor(Color.parseColor(color));

        if (negrita) {
            texto.setTypeface(
                    null,
                    Typeface.BOLD
            );
        }

        return texto;
    }

    // SEPARADOR
    private void agregarSeparador(LinearLayout tarjeta) {

        View separador = new View(this);

        separador.setBackgroundColor(
                Color.parseColor("#E8ECF1")
        );

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        parametros.setMargins(
                0,
                dp(12),
                0,
                dp(5)
        );

        tarjeta.addView(
                separador,
                parametros
        );
    }

    // FONDO REDONDEADO
    private GradientDrawable crearFondo(
            String color,
            int radio
    ) {

        GradientDrawable fondo = new GradientDrawable();

        fondo.setColor(Color.parseColor(color));
        fondo.setCornerRadius(dp(radio));

        return fondo;
    }

    // CONVERTIR DP
    private int dp(int valor) {

        return (int) (
                valor * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    @Override
    protected void onDestroy() {

        if (queue != null) {
            queue.cancelAll(TAG);
        }

        super.onDestroy();
    }
}