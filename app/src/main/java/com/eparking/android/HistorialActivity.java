
package com.eparking.android;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class HistorialActivity extends AppCompatActivity {

    private TextView tvResumenHistorial;
    private TextView tvListaHistorial;

    private TextView tvTotalHistorial;
    private TextView tvActivosHistorial;
    private TextView tvFinalizadosHistorial;
    private TextView tvPagadosHistorial;

    private LinearLayout contenedorHistorial;

    private RequestQueue queue;
    private int usuarioId;

    private static final String URL_BASE =
            "http://192.168.1.4:8081/eparking/api/historial";

    private static final String TAG = "EPARKING_HISTORIAL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        tvResumenHistorial = findViewById(R.id.tvResumenHistorial);
        tvListaHistorial = findViewById(R.id.tvListaHistorial);

        tvTotalHistorial = findViewById(R.id.tvTotalHistorial);
        tvActivosHistorial = findViewById(R.id.tvActivosHistorial);
        tvFinalizadosHistorial = findViewById(R.id.tvFinalizadosHistorial);
        tvPagadosHistorial = findViewById(R.id.tvPagadosHistorial);

        contenedorHistorial = findViewById(R.id.contenedorHistorial);

        SharedPreferences preferences = getSharedPreferences(
                "EPARKING_SESSION",
                MODE_PRIVATE
        );

        usuarioId = preferences.getInt("usuarioId", -1);

        queue = Volley.newRequestQueue(getApplicationContext());
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarHistorial();
    }

    private void cargarHistorial() {

        if (usuarioId <= 0) {
            tvListaHistorial.setVisibility(View.VISIBLE);
            tvListaHistorial.setText(
                    "No se encontró una sesión de usuario válida."
            );
            limpiarResumen();
            return;
        }

        String urlUsuario = URL_BASE + "?usuarioId=" + usuarioId;

        Log.d(TAG, "Consultando historial: " + urlUsuario);

        queue.cancelAll("consulta_historial");

        tvListaHistorial.setVisibility(View.VISIBLE);
        tvListaHistorial.setText("Cargando historial...");
        contenedorHistorial.removeAllViews();

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                urlUsuario,
                null,

                response -> {
                    Log.d(TAG, "Historial recibido: " + response);
                    mostrarHistorial(response);
                },

                error -> {
                    Log.e(TAG, "Error consultando historial", error);

                    tvListaHistorial.setVisibility(View.VISIBLE);
                    tvListaHistorial.setText(
                            "No se pudo cargar el historial. Verifica la conexión con el servidor."
                    );

                    limpiarResumen();

                    Toast.makeText(
                            this,
                            "No se pudo cargar el historial",
                            Toast.LENGTH_LONG
                    ).show();
                }
        );

        request.setTag("consulta_historial");
        queue.add(request);
    }

    private void mostrarHistorial(JSONArray historial) {

        contenedorHistorial.removeAllViews();

        int cantidad = 0;
        int activas = 0;
        int finalizadas = 0;
        int pagados = 0;

        for (int i = 0; i < historial.length(); i++) {

            try {
                JSONObject registro = historial.getJSONObject(i);

                int id = registro.optInt("id", 0);
                int historialId = registro.optInt("historialId", 0);

                String fecha = limpiarDato(
                        registro.optString("fecha", ""),
                        "No disponible"
                );

                String vehiculo = limpiarDato(
                        registro.optString("vehiculo", ""),
                        "No disponible"
                );

                String cupo = limpiarDato(
                        registro.optString("cupo", ""),
                        "No disponible"
                );

                String estado = limpiarDato(
                        registro.optString("estado", ""),
                        "Sin estado"
                );

                agregarTarjetaHistorial(
                        historialId != 0 ? historialId : id,
                        fecha,
                        vehiculo,
                        cupo,
                        estado
                );

                cantidad++;

                if (estado.equalsIgnoreCase("ACTIVA")
                        || estado.equalsIgnoreCase("ACTIVO")) {
                    activas++;
                }

                if (estado.equalsIgnoreCase("FINALIZADA")
                        || estado.equalsIgnoreCase("FINALIZADO")) {
                    finalizadas++;
                }

                if (estado.equalsIgnoreCase("PAGADO")
                        || estado.equalsIgnoreCase("APROBADO")) {
                    pagados++;
                }

            } catch (Exception e) {
                Log.e(TAG, "Error leyendo registro", e);
            }
        }

        tvTotalHistorial.setText(String.valueOf(cantidad));
        tvActivosHistorial.setText(String.valueOf(activas));
        tvFinalizadosHistorial.setText(String.valueOf(finalizadas));
        tvPagadosHistorial.setText(String.valueOf(pagados));

        if (cantidad == 0) {
            tvListaHistorial.setVisibility(View.VISIBLE);
            tvListaHistorial.setText(
                    "Todavía no tienes actividad registrada."
            );
        } else {
            tvListaHistorial.setVisibility(View.GONE);
        }
    }

    private void agregarTarjetaHistorial(
            int id,
            String fecha,
            String vehiculo,
            String cupo,
            String estado
    ) {

        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setPadding(18, 16, 18, 16);

        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(Color.WHITE);
        fondo.setCornerRadius(18);

        tarjeta.setBackground(fondo);
        tarjeta.setElevation(3);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametros.setMargins(0, 0, 0, 16);
        tarjeta.setLayoutParams(parametros);

        LinearLayout filaTitulo = new LinearLayout(this);
        filaTitulo.setOrientation(LinearLayout.HORIZONTAL);
        filaTitulo.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView titulo = new TextView(this);
        titulo.setText("Registro #" + id);
        titulo.setTextColor(Color.rgb(30, 58, 95));
        titulo.setTextSize(17);
        titulo.setTypeface(null, Typeface.BOLD);

        filaTitulo.addView(
                titulo,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView etiquetaEstado = new TextView(this);
        etiquetaEstado.setText(estado);
        etiquetaEstado.setTextSize(11);
        etiquetaEstado.setTypeface(null, Typeface.BOLD);
        etiquetaEstado.setPadding(10, 6, 10, 6);

        GradientDrawable fondoEstado = new GradientDrawable();
        fondoEstado.setCornerRadius(30);

        int colorTexto;
        int colorFondo;

        if (estado.equalsIgnoreCase("ACTIVO")
                || estado.equalsIgnoreCase("ACTIVA")) {
            colorTexto = Color.rgb(27, 119, 75);
            colorFondo = Color.rgb(226, 245, 235);

        } else if (estado.equalsIgnoreCase("FINALIZADO")
                || estado.equalsIgnoreCase("FINALIZADA")) {
            colorTexto = Color.rgb(74, 91, 112);
            colorFondo = Color.rgb(235, 239, 244);

        } else if (estado.equalsIgnoreCase("PAGADO")
                || estado.equalsIgnoreCase("APROBADO")) {
            colorTexto = Color.rgb(27, 119, 75);
            colorFondo = Color.rgb(226, 245, 235);

        } else {
            colorTexto = Color.rgb(157, 105, 28);
            colorFondo = Color.rgb(252, 243, 222);
        }

        fondoEstado.setColor(colorFondo);
        etiquetaEstado.setBackground(fondoEstado);
        etiquetaEstado.setTextColor(colorTexto);

        filaTitulo.addView(etiquetaEstado);
        tarjeta.addView(filaTitulo);

        agregarDato(tarjeta, "📅 Fecha", fecha);
        agregarDato(tarjeta, "🚗 Vehículo", vehiculo);
        agregarDato(tarjeta, "🅿️ Cupo", cupo);

        contenedorHistorial.addView(tarjeta);
    }

    private void agregarDato(
            LinearLayout tarjeta,
            String etiqueta,
            String valor
    ) {

        TextView dato = new TextView(this);
        dato.setText(etiqueta + ": " + valor);
        dato.setTextColor(Color.rgb(91, 103, 118));
        dato.setTextSize(14);
        dato.setPadding(2, 11, 2, 0);

        tarjeta.addView(dato);
    }

    private String limpiarDato(String valor, String predeterminado) {

        if (valor == null
                || valor.trim().isEmpty()
                || valor.equalsIgnoreCase("null")) {
            return predeterminado;
        }

        return valor;
    }

    private void limpiarResumen() {
        tvTotalHistorial.setText("0");
        tvActivosHistorial.setText("0");
        tvFinalizadosHistorial.setText("0");
        tvPagadosHistorial.setText("0");
        contenedorHistorial.removeAllViews();
    }

    @Override
    protected void onDestroy() {
        if (queue != null) {
            queue.cancelAll("consulta_historial");
        }
        super.onDestroy();
    }
}
