
package com.eparking.android;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class AgregarVehiculoActivity extends AppCompatActivity {

    private EditText etPlaca;
    private EditText etTipo;
    private EditText etColor;
    private EditText etPropietario;

    private Button btnGuardarVehiculo;
    private Button btnCancelarVehiculo;

    private RequestQueue queue;
    private boolean guardando = false;

    private static final String URL =
            "http://192.168.1.4:8081/eparking/api/vehiculos";

    private static final String TAG = "EPARKING_AGREGAR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_vehiculo);

        etPlaca = findViewById(R.id.etPlaca);
        etTipo = findViewById(R.id.etTipo);
        etColor = findViewById(R.id.etColor);
        etPropietario = findViewById(R.id.etPropietario);

        btnGuardarVehiculo = findViewById(R.id.btnGuardarVehiculo);
        btnCancelarVehiculo = findViewById(R.id.btnCancelarVehiculo);

        queue = Volley.newRequestQueue(getApplicationContext());

        btnGuardarVehiculo.setOnClickListener(v -> guardarVehiculo());

        btnCancelarVehiculo.setOnClickListener(v -> finish());
    }

    private void guardarVehiculo() {

        if (guardando) {
            return;
        }

        String placa = etPlaca.getText().toString()
                .trim().toUpperCase();

        String tipo = etTipo.getText().toString().trim();
        String color = etColor.getText().toString().trim();
        String propietario = etPropietario.getText().toString().trim();

        if (placa.isEmpty()) {
            etPlaca.setError("Ingrese la placa");
            etPlaca.requestFocus();
            return;
        }

        if (tipo.isEmpty()) {
            etTipo.setError("Ingrese el tipo de vehículo");
            etTipo.requestFocus();
            return;
        }

        if (color.isEmpty()) {
            etColor.setError("Ingrese el color");
            etColor.requestFocus();
            return;
        }

        if (propietario.isEmpty()) {
            etPropietario.setError("Ingrese el propietario");
            etPropietario.requestFocus();
            return;
        }

        SharedPreferences preferences = getSharedPreferences(
                "EPARKING_SESSION",
                MODE_PRIVATE
        );

        int usuarioId = preferences.getInt("usuarioId", -1);

        if (usuarioId <= 0) {
            Toast.makeText(
                    this,
                    "No se encontró la sesión del usuario.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        try {
            JSONObject datosVehiculo = new JSONObject();

            datosVehiculo.put("placa", placa);
            datosVehiculo.put("tipo", tipo);
            datosVehiculo.put("color", color);
            datosVehiculo.put("propietario", propietario);
            datosVehiculo.put("usuarioId", usuarioId);

            guardando = true;
            btnGuardarVehiculo.setEnabled(false);
            btnGuardarVehiculo.setText("Guardando...");

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    URL,
                    datosVehiculo,

                    response -> {
                        Log.d(TAG, "Vehículo registrado: " + response);

                        Toast.makeText(
                                this,
                                "Vehículo registrado correctamente.",
                                Toast.LENGTH_LONG
                        ).show();

                        setResult(RESULT_OK);
                        finish();
                    },

                    error -> {
                        Log.e(TAG, "Error registrando vehículo", error);

                        guardando = false;
                        btnGuardarVehiculo.setEnabled(true);
                        btnGuardarVehiculo.setText("Guardar vehículo");

                        if (error.networkResponse != null) {
                            int codigo = error.networkResponse.statusCode;
                            String respuesta = "";

                            if (error.networkResponse.data != null) {
                                respuesta = new String(
                                        error.networkResponse.data
                                );
                            }

                            Log.e(TAG, "Respuesta del servidor: " + respuesta);

                            if (codigo == 409) {
                                etPlaca.setError(
                                        "Esta placa ya está registrada."
                                );
                                etPlaca.requestFocus();
                                return;
                            }

                            Toast.makeText(
                                    this,
                                    "No se pudo registrar. Error HTTP: " + codigo,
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

            request.setRetryPolicy(new DefaultRetryPolicy(
                    15000,
                    0,
                    1.0f
            ));

            request.setTag(TAG);
            queue.add(request);

        } catch (Exception e) {
            Log.e(TAG, "Error preparando los datos", e);

            guardando = false;
            btnGuardarVehiculo.setEnabled(true);
            btnGuardarVehiculo.setText("Guardar vehículo");

            Toast.makeText(
                    this,
                    "Error al preparar los datos del vehículo.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (queue != null) {
            queue.cancelAll(TAG);
        }
        super.onDestroy();
    }
}
