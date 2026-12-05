package com.eparking.android;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RegistrarPagoActivity extends AppCompatActivity {

    private EditText etReservaIdPago;
    private Spinner spMetodoPago;
    private TextView tvTotalPago;
    private TextView tvFechaHoraPago;
    private Button btnGuardarPago;
    private Button btnCancelarPago;

    private RequestQueue queue;

    private static final String URL =
            "http://192.168.1.4:8081/eparking/api/pagos";

    private int usuarioId;
    private int reservaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_pago);

        etReservaIdPago = findViewById(R.id.etReservaIdPago);
        spMetodoPago = findViewById(R.id.spMetodoPago);
        tvTotalPago = findViewById(R.id.tvTotalPago);
        tvFechaHoraPago = findViewById(R.id.tvFechaHoraPago);

        btnGuardarPago = findViewById(R.id.btnGuardarPago);
        btnCancelarPago = findViewById(R.id.btnCancelarPago);

        queue = Volley.newRequestQueue(getApplicationContext());

        SharedPreferences preferences = getSharedPreferences(
                "EPARKING_SESSION",
                MODE_PRIVATE
        );

        usuarioId = preferences.getInt("usuarioId", -1);
        reservaId = getIntent().getIntExtra("reservaId", -1);

        configurarFormulario();

        btnGuardarPago.setOnClickListener(v -> registrarPago());
        btnCancelarPago.setOnClickListener(v -> finish());
    }

    private void configurarFormulario() {

        String[] metodos = {
                "Efectivo",
                "Tarjeta",
                "Transferencia"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                metodos
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spMetodoPago.setAdapter(adapter);

        if (reservaId > 0) {
            etReservaIdPago.setText(String.valueOf(reservaId));
            etReservaIdPago.setEnabled(false);
        }

        tvTotalPago.setText("$7.000 COP");

        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy - hh:mm a",
                new Locale("es", "CO")
        );

        tvFechaHoraPago.setText(formato.format(new Date()));
    }

    private void registrarPago() {

        if (usuarioId <= 0) {
            Toast.makeText(
                    this,
                    "No se encontró la sesión del usuario.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String textoReserva = etReservaIdPago.getText().toString().trim();

        try {
            reservaId = Integer.parseInt(textoReserva);
        } catch (NumberFormatException e) {
            etReservaIdPago.setError("Ingresa una reserva válida");
            return;
        }

        if (reservaId <= 0) {
            etReservaIdPago.setError("Reserva no válida");
            return;
        }

        String metodoPago = spMetodoPago.getSelectedItem().toString();

        JSONObject datos = new JSONObject();

        try {
            datos.put("usuarioId", usuarioId);
            datos.put("reservaId", reservaId);
            datos.put("metodoPago", metodoPago);

        } catch (JSONException e) {
            Toast.makeText(
                    this,
                    "No se pudieron preparar los datos del pago.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        btnGuardarPago.setEnabled(false);
        btnGuardarPago.setText("REGISTRANDO...");

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                URL,
                datos,

                response -> {
                    Toast.makeText(
                            this,
                            "Pago registrado correctamente.",
                            Toast.LENGTH_LONG
                    ).show();

                    setResult(RESULT_OK);
                    finish();
                },

                error -> {
                    btnGuardarPago.setEnabled(true);
                    btnGuardarPago.setText("CONFIRMAR PAGO");

                    Toast.makeText(
                            this,
                            obtenerMensajeError(error),
                            Toast.LENGTH_LONG
                    ).show();
                }
        );

        request.setShouldCache(false);
        queue.add(request);
    }

    private String obtenerMensajeError(VolleyError error) {

        if (error.networkResponse != null
                && error.networkResponse.data != null) {

            try {
                String respuesta = new String(
                        error.networkResponse.data,
                        StandardCharsets.UTF_8
                );

                JSONObject json = new JSONObject(respuesta);

                return json.optString(
                        "mensaje",
                        "Error al registrar el pago."
                );

            } catch (Exception e) {
                return "Error HTTP: "
                        + error.networkResponse.statusCode;
            }
        }

        return "No fue posible conectar con el servidor.";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (queue != null) {
            queue.cancelAll(this);
        }
    }
}
