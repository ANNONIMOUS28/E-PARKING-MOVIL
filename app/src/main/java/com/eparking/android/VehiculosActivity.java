package com.eparking.android;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONObject;

public class VehiculosActivity extends AppCompatActivity {

    private TextView tvListaVehiculos;
    private TextView tvCantidadVehiculos;
    private LinearLayout contenedorVehiculos;
    private Button btnAgregarVehiculo;
    private BottomNavigationView bottomNavigation;

    private RequestQueue queue;

    private static final String URL =
            "http://192.168.1.4:8081/eparking/api/vehiculos";

    private static final String TAG = "EPARKING_VEHICULOS";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehiculos);

        // Inicializar componentes
        tvListaVehiculos = findViewById(R.id.tvListaVehiculos);
        tvCantidadVehiculos = findViewById(R.id.tvCantidadVehiculos);
        contenedorVehiculos = findViewById(R.id.contenedorVehiculos);
        btnAgregarVehiculo = findViewById(R.id.btnAgregarVehiculo);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Configurar servidor
        queue = Volley.newRequestQueue(getApplicationContext());

        // Configurar menú inferior existente
        NavegacionInferior.configurar(
                this,
                bottomNavigation,
                R.id.nav_inicio
        );

        // Abrir formulario para agregar vehículo
        btnAgregarVehiculo.setOnClickListener(v -> {
            Intent intent = new Intent(
                    VehiculosActivity.this,
                    AgregarVehiculoActivity.class
            );

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarVehiculos();
    }

    // CONSULTAR VEHÍCULOS DEL USUARIO
    private void cargarVehiculos() {

        SharedPreferences preferences = getSharedPreferences(
                "EPARKING_SESSION",
                MODE_PRIVATE
        );

        int usuarioId = preferences.getInt("usuarioId", -1);

        if (usuarioId <= 0) {
            tvListaVehiculos.setVisibility(View.VISIBLE);
            tvListaVehiculos.setText(
                    "No se pudo identificar al usuario."
            );

            tvCantidadVehiculos.setText("0");
            contenedorVehiculos.removeAllViews();
            return;
        }

        tvListaVehiculos.setVisibility(View.VISIBLE);
        tvListaVehiculos.setText("Cargando vehículos...");

        contenedorVehiculos.removeAllViews();

        String urlConUsuario = URL + "?usuarioId=" + usuarioId;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                urlConUsuario,
                null,

                response -> {
                    try {
                        contenedorVehiculos.removeAllViews();

                        int cantidad = response.length();

                        tvCantidadVehiculos.setText(
                                String.valueOf(cantidad)
                        );

                        if (cantidad == 0) {
                            tvListaVehiculos.setVisibility(View.VISIBLE);
                            tvListaVehiculos.setText(
                                    "Aún no tienes vehículos registrados."
                            );
                            return;
                        }

                        tvListaVehiculos.setVisibility(View.GONE);

                        for (int i = 0; i < cantidad; i++) {

                            JSONObject vehiculo =
                                    response.getJSONObject(i);

                            int id = vehiculo.optInt("id", 0);

                            String placa = vehiculo.optString(
                                    "placa",
                                    ""
                            );

                            String tipo = vehiculo.optString(
                                    "tipo",
                                    ""
                            );

                            String color = vehiculo.optString(
                                    "color",
                                    ""
                            );

                            String propietario = vehiculo.optString(
                                    "propietario",
                                    ""
                            );

                            agregarTarjeta(
                                    id,
                                    placa,
                                    tipo,
                                    color,
                                    propietario
                            );
                        }

                    } catch (Exception e) {

                        Log.e(
                                TAG,
                                "Error procesando vehículos",
                                e
                        );

                        tvListaVehiculos.setVisibility(View.VISIBLE);
                        tvListaVehiculos.setText(
                                "No fue posible mostrar los vehículos."
                        );
                    }
                },

                error -> {

                    Log.e(
                            TAG,
                            "Error consultando vehículos",
                            error
                    );

                    tvCantidadVehiculos.setText("0");
                    tvListaVehiculos.setVisibility(View.VISIBLE);

                    tvListaVehiculos.setText(
                            "No fue posible consultar los vehículos."
                    );

                    if (error.networkResponse != null) {

                        Toast.makeText(
                                this,
                                "Error HTTP: " +
                                        error.networkResponse.statusCode,
                                Toast.LENGTH_LONG
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                "No hubo respuesta del servidor.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        request.setRetryPolicy(
                new DefaultRetryPolicy(
                        15000,
                        0,
                        1.0f
                )
        );

        request.setTag(TAG);
        queue.add(request);
    }

    // CREAR TARJETA DE VEHÍCULO
    private void agregarTarjeta(
            int id,
            String placa,
            String tipo,
            String color,
            String propietario
    ) {

        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);

        tarjeta.setPadding(
                dp(18),
                dp(16),
                dp(18),
                dp(16)
        );

        tarjeta.setBackground(crearFondo("#FFFFFF", 16));
        tarjeta.setElevation(dp(3));
        tarjeta.setTag(id);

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

        // Placa
        TextView encabezado = crearTexto(
                "🚗  " + placa,
                19,
                "#1E3A5F",
                true
        );

        tarjeta.addView(encabezado);

        // Información del vehículo
        agregarDato(tarjeta, "Tipo de vehículo", tipo);
        agregarDato(tarjeta, "Color", color);
        agregarDato(tarjeta, "Propietario", propietario);

        // Contenedor de botones
        LinearLayout botones = new LinearLayout(this);
        botones.setOrientation(LinearLayout.HORIZONTAL);
        botones.setPadding(0, dp(14), 0, 0);

        // Botón editar
        Button btnEditar = crearBoton(
                "Editar",
                "#1E3A5F"
        );

        // Botón eliminar
        Button btnEliminar = crearBoton(
                "Eliminar",
                "#C62828"
        );

        LinearLayout.LayoutParams parametrosBoton =
                new LinearLayout.LayoutParams(
                        0,
                        dp(48),
                        1
                );

        parametrosBoton.setMargins(
                dp(4),
                0,
                dp(4),
                0
        );

        botones.addView(btnEditar, parametrosBoton);
        botones.addView(btnEliminar, parametrosBoton);

        tarjeta.addView(botones);

        contenedorVehiculos.addView(tarjeta);

        // Acción de editar
        btnEditar.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "La edición todavía no está conectada al servidor.",
                    Toast.LENGTH_LONG
            ).show();

        });

        // Acción de eliminar
        btnEliminar.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Eliminar vehículo")
                    .setMessage(
                            "¿Deseas eliminar el vehículo con placa " +
                                    placa + "?"
                    )
                    .setNegativeButton(
                            "Cancelar",
                            (dialog, which) -> dialog.dismiss()
                    )
                    .setPositiveButton(
                            "Eliminar",
                            (dialog, which) -> {

                                Toast.makeText(
                                        this,
                                        "La eliminación todavía no está conectada al servidor.",
                                        Toast.LENGTH_LONG
                                ).show();

                            }
                    )
                    .show();
        });
    }

    // CREAR BOTÓN
    private Button crearBoton(
            String texto,
            String color
    ) {

        Button boton = new Button(this);

        boton.setText(texto);
        boton.setTextSize(14);
        boton.setTextColor(Color.WHITE);
        boton.setAllCaps(false);

        boton.setBackgroundTintList(
                ColorStateList.valueOf(
                        Color.parseColor(color)
                )
        );

        return boton;
    }

    // AGREGAR DATO A LA TARJETA
    private void agregarDato(
            LinearLayout tarjeta,
            String etiqueta,
            String valor
    ) {

        TextView dato = crearTexto(
                etiqueta + ": " + valor,
                14,
                "#5A6675",
                false
        );

        dato.setPadding(
                dp(2),
                dp(9),
                dp(2),
                0
        );

        tarjeta.addView(dato);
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
        texto.setTextColor(Color.parseColor(color));
        texto.setTextSize(tamano);

        if (negrita) {
            texto.setTypeface(
                    null,
                    Typeface.BOLD
            );
        }

        return texto;
    }

    // CREAR FONDO REDONDEADO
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