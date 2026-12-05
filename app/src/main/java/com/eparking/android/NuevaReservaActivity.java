package com.eparking.android;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class NuevaReservaActivity extends AppCompatActivity {

    private EditText etVehiculoId;
    private EditText etCupo;

    private TextView tvFechaAutomatica;
    private TextView tvHoraAutomatica;

    private Button btnReservar;
    private RequestQueue queue;

    private static final String URL =
            "http://192.168.1.4:8081/eparking/api/reservas";

    private static final String ZONA_HORARIA = "America/Bogota";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_reserva);

        etVehiculoId = findViewById(R.id.etVehiculoId);
        etCupo = findViewById(R.id.etCupo);

        tvFechaAutomatica = findViewById(R.id.tvFechaAutomatica);
        tvHoraAutomatica = findViewById(R.id.tvHoraAutomatica);

        btnReservar = findViewById(R.id.btnReservar);

        Button btnCancelarReserva =
                findViewById(R.id.btnCancelarReserva);

        queue = Volley.newRequestQueue(getApplicationContext());

        mostrarFechaHoraActual();

        // Recibir el cupo seleccionado desde DisponibilidadActivity.
        String cupoSeleccionado =
                getIntent().getStringExtra("cupoSeleccionado");

        if (cupoSeleccionado != null &&
                !cupoSeleccionado.trim().isEmpty()) {

            etCupo.setText(cupoSeleccionado);

            etCupo.setFocusable(false);
            etCupo.setFocusableInTouchMode(false);
            etCupo.setCursorVisible(false);
        }

        btnReservar.setOnClickListener(v -> registrarReserva());

        btnCancelarReserva.setOnClickListener(v -> finish());
    }

    private String formatearFecha(Date fecha, String formato) {

        SimpleDateFormat sdf =
                new SimpleDateFormat(formato, Locale.US);

        sdf.setTimeZone(TimeZone.getTimeZone(ZONA_HORARIA));

        return sdf.format(fecha);
    }

    private void mostrarFechaHoraActual() {

        Date ahora = new Date();

        tvFechaAutomatica.setText(
                formatearFecha(ahora, "dd/MM/yyyy")
        );

        tvHoraAutomatica.setText(
                formatearFecha(ahora, "HH:mm")
        );
    }

    private void registrarReserva() {

        String vehiculoTexto =
                etVehiculoId.getText().toString().trim();

        String cupo =
                etCupo.getText().toString().trim();

        // Validar vehículo.
        if (vehiculoTexto.isEmpty()) {

            etVehiculoId.setError("Ingresa el ID del vehículo");
            etVehiculoId.requestFocus();
            return;
        }

        // Validar cupo.
        if (cupo.isEmpty()) {

            etCupo.setError("Selecciona un espacio de parqueo");
            etCupo.requestFocus();
            return;
        }

        // Validar el ID.
        int vehiculoId;

        try {

            vehiculoId = Integer.parseInt(vehiculoTexto);

            if (vehiculoId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            etVehiculoId.setError("Ingresa un ID de vehículo válido");
            etVehiculoId.requestFocus();
            return;
        }

        // Obtener el usuario de la sesión.
        SharedPreferences preferences =
                getSharedPreferences("EPARKING_SESSION", MODE_PRIVATE);

        int usuarioId = preferences.getInt("usuarioId", -1);

        if (usuarioId == -1) {

            Toast.makeText(
                    this,
                    "No se encontró el usuario de la sesión",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        try {

            // Capturar fecha y hora al confirmar.
            Date ahora = new Date();

            String fecha =
                    formatearFecha(ahora, "yyyy-MM-dd");

            String hora =
                    formatearFecha(ahora, "HH:mm:ss");

            mostrarFechaHoraActual();

            // Preparar los datos de la reserva.
            JSONObject json = new JSONObject();

            json.put("usuarioId", usuarioId);
            json.put("vehiculoId", vehiculoId);
            json.put("cupo", cupo);
            json.put("fecha", fecha);
            json.put("hora", hora);

            Log.d(
                    "EPARKING_RESERVA",
                    "JSON enviado: " + json
            );

            // Evitar varios envíos seguidos.
            btnReservar.setEnabled(false);
            btnReservar.setText("REGISTRANDO...");

            JsonObjectRequest request =
                    new JsonObjectRequest(
                            Request.Method.POST,
                            URL,
                            json,

                            response -> {

                                Log.d(
                                        "EPARKING_RESERVA",
                                        "Reserva registrada: " + response
                                );

                                Toast.makeText(
                                        this,
                                        "Reserva registrada correctamente",
                                        Toast.LENGTH_LONG
                                ).show();

                                finish();
                            },

                            error -> {

                                Log.e(
                                        "EPARKING_RESERVA",
                                        "Error registrando reserva",
                                        error
                                );

                                String mensaje = obtenerMensajeError(error);

                                Toast.makeText(
                                        this,
                                        mensaje,
                                        Toast.LENGTH_LONG
                                ).show();

                                // Permitir otro intento.
                                btnReservar.setEnabled(true);
                                btnReservar.setText("CONFIRMAR RESERVA");
                            }
                    );

            queue.add(request);

        } catch (Exception e) {

            Log.e(
                    "EPARKING_RESERVA",
                    "Error preparando la reserva",
                    e
            );

            Toast.makeText(
                    this,
                    "Error preparando la reserva",
                    Toast.LENGTH_LONG
            ).show();

            btnReservar.setEnabled(true);
            btnReservar.setText("CONFIRMAR RESERVA");
        }
    }

    private String obtenerMensajeError(VolleyError error) {

        if (error.networkResponse != null) {

            int codigo = error.networkResponse.statusCode;

            if (error.networkResponse.data != null) {

                try {

                    String respuesta = new String(
                            error.networkResponse.data,
                            StandardCharsets.UTF_8
                    );

                    JSONObject json = new JSONObject(respuesta);

                    String mensaje = json.optString("mensaje", "");

                    if (!mensaje.trim().isEmpty()) {
                        return mensaje;
                    }

                } catch (Exception e) {

                    Log.e(
                            "EPARKING_RESERVA",
                            "No se pudo interpretar el mensaje del servidor",
                            e
                    );
                }
            }

            if (codigo == 404) {
                return "No encontramos un vehículo con ese ID asociado a tu cuenta.";
            }

            if (codigo == 409) {
                return "Este vehículo ya tiene una reserva activa.";
            }

            if (codigo == 400) {
                return "Verifica los datos ingresados para la reserva.";
            }

            if (codigo >= 500) {
                return "Ocurrió un problema en el servidor. Intenta nuevamente.";
            }
        }

        return "No se pudo registrar la reserva. Verifica tu conexión.";
    }
}