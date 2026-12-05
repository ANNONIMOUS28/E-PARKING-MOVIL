package com.eparking.android;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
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
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReservasActivity extends AppCompatActivity {

    private TextView tvTotalReservas;
    private TextView tvReservasActivas;
    private TextView tvMensajeLista;

    private LinearLayout llListaReservas;

    private BottomNavigationView bottomNavigation;

    private RequestQueue queue;

    private int usuarioId;

    private static final String URL =
            "http://192.168.1.4:8081/eparking/api/reservas";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservas);

        tvTotalReservas = findViewById(R.id.tvTotalReservas);
        tvReservasActivas = findViewById(R.id.tvReservasActivas);
        tvMensajeLista = findViewById(R.id.tvMensajeLista);

        llListaReservas = findViewById(R.id.llListaReservas);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        Button btnNuevaReserva =
                findViewById(R.id.btnNuevaReserva);

        Button btnActualizarReservas =
                findViewById(R.id.btnActualizarReservas);

        SharedPreferences preferences =
                getSharedPreferences("EPARKING_SESSION", MODE_PRIVATE);

        usuarioId = preferences.getInt("usuarioId", -1);

        queue = Volley.newRequestQueue(getApplicationContext());

        btnNuevaReserva.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ReservasActivity.this,
                    NuevaReservaActivity.class
            );
            startActivity(intent);
        });

        btnActualizarReservas.setOnClickListener(v -> cargarReservas());

        NavegacionInferior.configurar(
                this,
                bottomNavigation,
                R.id.nav_reservas
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarReservas();
    }

    // ======================================================
    // CONSULTAR RESERVAS DEL USUARIO
    // ======================================================

    private void cargarReservas() {

        if (usuarioId <= 0) {

            tvMensajeLista.setVisibility(TextView.VISIBLE);
            tvMensajeLista.setText(
                    "No se encontró una sesión de usuario válida."
            );

            tvTotalReservas.setText("0");
            tvReservasActivas.setText("0");
            llListaReservas.removeAllViews();

            return;
        }

        tvMensajeLista.setVisibility(TextView.VISIBLE);
        tvMensajeLista.setText("Actualizando tus reservas...");

        llListaReservas.removeAllViews();

        String urlUsuario = URL + "?usuarioId=" + usuarioId;

        Log.d(
                "EPARKING_RESERVAS",
                "Consultando reservas: " + urlUsuario
        );

        queue.cancelAll("consulta_reservas");

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                urlUsuario,
                null,

                response -> {
                    Log.d(
                            "EPARKING_RESERVAS",
                            "Reservas recibidas: " + response
                    );
                    mostrarReservas(response);
                },

                error -> {
                    Log.e(
                            "EPARKING_RESERVAS",
                            "Error consultando reservas",
                            error
                    );

                    tvMensajeLista.setVisibility(TextView.VISIBLE);
                    tvMensajeLista.setText(
                            "No se pudieron cargar tus reservas. " +
                                    "Verifica tu conexión e intenta nuevamente."
                    );

                    Toast.makeText(
                            this,
                            "Error al consultar las reservas",
                            Toast.LENGTH_LONG
                    ).show();
                }
        );

        request.setTag("consulta_reservas");
        queue.add(request);
    }

    // ======================================================
    // MOSTRAR RESERVAS
    // ======================================================

    private void mostrarReservas(JSONArray reservas) {

        llListaReservas.removeAllViews();

        int total = 0;
        int activas = 0;

        for (int i = 0; i < reservas.length(); i++) {

            try {

                JSONObject reserva = reservas.getJSONObject(i);

                int idUsuario = reserva.optInt("usuarioId", -1);

                if (idUsuario != usuarioId) {
                    continue;
                }

                int id = reserva.optInt("id", 0);
                int vehiculoId = reserva.optInt("vehiculoId", 0);

                String cupo = reserva.optString(
                        "cupo",
                        "No disponible"
                );

                String estado = reserva.optString(
                        "estado",
                        "ACTIVA"
                );

                if (estado == null ||
                        estado.trim().isEmpty() ||
                        estado.equalsIgnoreCase("null")) {
                    estado = "ACTIVA";
                }

                String fecha = reserva.optString("fecha", "");
                String hora = reserva.optString("hora", "");

                // Detectar si la reserva tiene un pago aprobado.
                boolean pagada = reserva.optBoolean("pagada", false);

                total++;

                if (esReservaActiva(estado)) {
                    activas++;
                }

                crearTarjetaReserva(
                        id,
                        vehiculoId,
                        cupo,
                        fecha,
                        hora,
                        estado,
                        pagada
                );

            } catch (Exception e) {

                Log.e(
                        "EPARKING_RESERVAS",
                        "Error leyendo reserva",
                        e
                );
            }
        }

        tvTotalReservas.setText(String.valueOf(total));
        tvReservasActivas.setText(String.valueOf(activas));

        if (total == 0) {

            tvMensajeLista.setVisibility(TextView.VISIBLE);
            tvMensajeLista.setText(
                    "Todavía no tienes reservas registradas.\n\n" +
                            "Selecciona \"Nueva reserva\" para comenzar."
            );

        } else {

            tvMensajeLista.setVisibility(TextView.GONE);
        }
    }

    // ======================================================
    // IDENTIFICAR RESERVAS ACTIVAS
    // ======================================================

    private boolean esReservaActiva(String estado) {

        if (estado == null) {
            return true;
        }

        String valor = estado.trim().toUpperCase(Locale.ROOT);

        return valor.equals("ACTIVA") ||
                valor.equals("ACTIVO") ||
                valor.equals("PENDIENTE");
    }

    // ======================================================
    // CREAR TARJETA VISUAL DE RESERVA
    // ======================================================

    private void crearTarjetaReserva(
            int id,
            int vehiculoId,
            String cupo,
            String fecha,
            String hora,
            String estado,
            boolean pagada) {

        MaterialCardView tarjeta = new MaterialCardView(this);

        LinearLayout.LayoutParams parametrosTarjeta =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametrosTarjeta.bottomMargin = dp(13);

        tarjeta.setLayoutParams(parametrosTarjeta);
        tarjeta.setCardBackgroundColor(Color.WHITE);
        tarjeta.setRadius(dp(16));
        tarjeta.setCardElevation(dp(2));
        tarjeta.setStrokeWidth(dp(1));
        tarjeta.setStrokeColor(Color.rgb(226, 232, 240));

        LinearLayout contenido = new LinearLayout(this);

        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setPadding(dp(16), dp(16), dp(16), dp(16));

        // Encabezado.
        LinearLayout encabezado = new LinearLayout(this);

        encabezado.setOrientation(LinearLayout.HORIZONTAL);
        encabezado.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvNumeroReserva = new TextView(this);

        tvNumeroReserva.setText("Reserva #" + id);
        tvNumeroReserva.setTextColor(Color.rgb(30, 58, 95));
        tvNumeroReserva.setTextSize(17);
        tvNumeroReserva.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams parametrosTitulo =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        encabezado.addView(tvNumeroReserva, parametrosTitulo);

        // Estado de la reserva.
        TextView tvEstado = new TextView(this);

        String estadoNormalizado =
                estado.trim().toUpperCase(Locale.ROOT);

        tvEstado.setText(estadoNormalizado);
        tvEstado.setTextSize(11);
        tvEstado.setTypeface(null, Typeface.BOLD);
        tvEstado.setPadding(dp(10), dp(6), dp(10), dp(6));

        aplicarEstiloEstado(tvEstado, estadoNormalizado);

        encabezado.addView(tvEstado);
        contenido.addView(encabezado);

        // Separador.
        TextView separador = new TextView(this);

        LinearLayout.LayoutParams parametrosSeparador =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        parametrosSeparador.topMargin = dp(12);
        parametrosSeparador.bottomMargin = dp(12);

        separador.setBackgroundColor(Color.rgb(226, 232, 240));

        contenido.addView(separador, parametrosSeparador);

        // Detalles.
        agregarDetalle(contenido, "Vehículo ID: " + vehiculoId);
        agregarDetalle(contenido, "Espacio de parqueo: " + cupo);
        agregarDetalle(contenido, "Fecha: " + formatearFecha(fecha));
        agregarDetalle(contenido, "Hora: " + formatearHora(hora));

        // Acción de pago.
        if (esReservaActiva(estado) && !pagada) {

            Button btnPagar = new Button(this);

            btnPagar.setText("REGISTRAR PAGO");
            btnPagar.setTextColor(Color.WHITE);
            btnPagar.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(21, 101, 192)
                    )
            );

            LinearLayout.LayoutParams parametrosBoton =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            dp(48)
                    );

            parametrosBoton.topMargin = dp(8);

            btnPagar.setOnClickListener(v -> {

                Intent intent = new Intent(
                        ReservasActivity.this,
                        RegistrarPagoActivity.class
                );

                intent.putExtra("reservaId", id);

                startActivity(intent);
            });

            contenido.addView(btnPagar, parametrosBoton);

        } else if (pagada) {

            TextView tvPagoRegistrado = new TextView(this);

            tvPagoRegistrado.setText("✓ Pago registrado correctamente");
            tvPagoRegistrado.setTextColor(Color.rgb(22, 131, 74));
            tvPagoRegistrado.setTextSize(13);
            tvPagoRegistrado.setTypeface(null, Typeface.BOLD);

            LinearLayout.LayoutParams parametrosPago =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            parametrosPago.topMargin = dp(10);

            contenido.addView(tvPagoRegistrado, parametrosPago);
        }

        tarjeta.addView(contenido);
        llListaReservas.addView(tarjeta);
    }

    // ======================================================
    // ESTILO SEGÚN EL ESTADO
    // ======================================================

    private void aplicarEstiloEstado(
            TextView vista,
            String estado) {

        int fondo;
        int texto;

        switch (estado) {

            case "ACTIVA":
            case "ACTIVO":
                fondo = Color.rgb(225, 245, 234);
                texto = Color.rgb(22, 131, 74);
                break;

            case "PENDIENTE":
                fondo = Color.rgb(255, 244, 219);
                texto = Color.rgb(148, 98, 0);
                break;

            case "FINALIZADA":
            case "FINALIZADO":
            case "COMPLETADA":
                fondo = Color.rgb(232, 241, 251);
                texto = Color.rgb(36, 91, 154);
                break;

            case "CANCELADA":
            case "CANCELADO":
                fondo = Color.rgb(253, 236, 236);
                texto = Color.rgb(180, 35, 24);
                break;

            default:
                fondo = Color.rgb(238, 242, 246);
                texto = Color.rgb(71, 85, 105);
                break;
        }

        GradientDrawable forma = new GradientDrawable();
        forma.setColor(fondo);
        forma.setCornerRadius(dp(20));

        vista.setBackground(forma);
        vista.setTextColor(texto);
    }

    // ======================================================
    // AGREGAR DETALLE
    // ======================================================

    private void agregarDetalle(
            LinearLayout contenedor,
            String texto) {

        TextView detalle = new TextView(this);

        detalle.setText(texto);
        detalle.setTextColor(Color.rgb(71, 85, 105));
        detalle.setTextSize(14);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametros.bottomMargin = dp(8);

        contenedor.addView(detalle, parametros);
    }

    // ======================================================
    // FORMATO DE FECHA
    // ======================================================

    private String formatearFecha(String fecha) {

        if (fecha == null || fecha.trim().isEmpty()) {
            return "No disponible";
        }

        try {

            SimpleDateFormat entrada =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US);

            entrada.setLenient(false);

            Date fechaConvertida = entrada.parse(fecha);

            if (fechaConvertida != null) {

                SimpleDateFormat salida =
                        new SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale.getDefault()
                        );

                return salida.format(fechaConvertida);
            }

        } catch (ParseException e) {

            Log.e(
                    "EPARKING_RESERVAS",
                    "No se pudo convertir la fecha: " + fecha,
                    e
            );
        }

        return fecha;
    }

    // ======================================================
    // FORMATO DE HORA
    // ======================================================

    private String formatearHora(String hora) {

        if (hora == null || hora.trim().isEmpty()) {
            return "No disponible";
        }

        if (hora.length() >= 5) {
            return hora.substring(0, 5);
        }

        return hora;
    }

    // ======================================================
    // CONVERTIR DP
    // ======================================================

    private int dp(int valor) {

        return (int) (
                valor * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }
}