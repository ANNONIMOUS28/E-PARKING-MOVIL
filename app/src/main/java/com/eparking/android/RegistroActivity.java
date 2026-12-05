package com.eparking.android;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegistroActivity extends AppCompatActivity {

    private EditText etNombre;
    private EditText etDocumento;
    private EditText etTelefono;
    private EditText etCorreoRegistro;
    private EditText etPasswordRegistro;
    private EditText etConfirmarPassword;

    private static final String URL =
            "http://192.168.1.4:8081/eparking/RegistroServlet";

    private static final String TAG = "EPARKING_REGISTRO";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_registro);

        // Campos del formulario
        etNombre = findViewById(R.id.etNombre);
        etDocumento = findViewById(R.id.etDocumento);
        etTelefono = findViewById(R.id.etTelefono);
        etCorreoRegistro = findViewById(R.id.etCorreoRegistro);
        etPasswordRegistro = findViewById(R.id.etPasswordRegistro);
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword);

        // Botón registrar
        Button btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> {

            registrarUsuario();

        });

        // Volver al login
        TextView tvVolverLogin = findViewById(R.id.tvVolverLogin);

        tvVolverLogin.setOnClickListener(v -> {

            Intent intent = new Intent(
                    RegistroActivity.this,
                    MainActivity.class
            );

            startActivity(intent);

            finish();
        });
    }

    private void registrarUsuario() {

        String nombre =
                etNombre.getText().toString().trim();

        String documento =
                etDocumento.getText().toString().trim();

        String telefono =
                etTelefono.getText().toString().trim();

        String correo =
                etCorreoRegistro.getText().toString().trim();

        String password =
                etPasswordRegistro.getText().toString().trim();

        String confirmarPassword =
                etConfirmarPassword.getText().toString().trim();


        // Validar nombre
        if (nombre.isEmpty()) {

            etNombre.setError("Ingrese su nombre");

            etNombre.requestFocus();

            return;
        }


        // Validar documento
        if (documento.isEmpty()) {

            etDocumento.setError("Ingrese su documento");

            etDocumento.requestFocus();

            return;
        }


        // Validar teléfono
        if (telefono.isEmpty()) {

            etTelefono.setError("Ingrese su teléfono");

            etTelefono.requestFocus();

            return;
        }


        // Validar correo
        if (correo.isEmpty()) {

            etCorreoRegistro.setError("Ingrese su correo");

            etCorreoRegistro.requestFocus();

            return;
        }


        // Validar contraseña
        if (password.isEmpty()) {

            etPasswordRegistro.setError("Ingrese una contraseña");

            etPasswordRegistro.requestFocus();

            return;
        }


        // Validar confirmación
        if (confirmarPassword.isEmpty()) {

            etConfirmarPassword.setError(
                    "Confirme su contraseña"
            );

            etConfirmarPassword.requestFocus();

            return;
        }


        // Validar que las contraseñas coincidan
        if (!password.equals(confirmarPassword)) {

            etConfirmarPassword.setError(
                    "Las contraseñas no coinciden"
            );

            etConfirmarPassword.requestFocus();

            Toast.makeText(
                    this,
                    "Las contraseñas no coinciden",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }


        Log.d(
                TAG,
                "Intentando registrar usuario: " + correo
        );


        // Crear cola de peticiones
        RequestQueue queue =
                Volley.newRequestQueue(this);


        // Crear petición POST
        StringRequest request =
                new StringRequest(
                        Request.Method.POST,
                        URL,

                        // Respuesta correcta
                        response -> {

                            Log.d(
                                    TAG,
                                    "Respuesta registro: " + response
                            );

                            try {

                                JSONObject json =
                                        new JSONObject(response);

                                String status =
                                        json.optString("status");

                                String mensaje =
                                        json.optString(
                                                "message",
                                                "Respuesta del servidor"
                                        );


                                if (status.equals("success")) {

                                    Toast.makeText(
                                            this,
                                            "Registro exitoso",
                                            Toast.LENGTH_LONG
                                    ).show();


                                    // Regresar al login
                                    Intent intent =
                                            new Intent(
                                                    RegistroActivity.this,
                                                    MainActivity.class
                                            );

                                    // Evitar regresar nuevamente
                                    // al formulario de registro
                                    intent.setFlags(
                                            Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                                    );

                                    startActivity(intent);

                                    finish();

                                } else {

                                    Toast.makeText(
                                            this,
                                            mensaje,
                                            Toast.LENGTH_LONG
                                    ).show();
                                }

                            } catch (Exception e) {

                                Log.e(
                                        TAG,
                                        "Error procesando respuesta del registro",
                                        e
                                );

                                Toast.makeText(
                                        this,
                                        "Error procesando la respuesta del servidor",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        },

                        // Error de conexión
                        error -> {

                            Log.e(
                                    TAG,
                                    "Error en registro",
                                    error
                            );


                            if (error.networkResponse != null) {

                                int codigo =
                                        error.networkResponse.statusCode;

                                Toast.makeText(
                                        this,
                                        "Error HTTP: " + codigo,
                                        Toast.LENGTH_LONG
                                ).show();

                            } else {

                                Toast.makeText(
                                        this,
                                        "No hubo respuesta del servidor",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                ) {

                    @Override
                    protected Map<String, String> getParams() {

                        Map<String, String> params =
                                new HashMap<>();

                        // Acción del registro
                        params.put(
                                "action",
                                "register"
                        );

                        // Datos enviados al Servlet
                        params.put(
                                "nombre",
                                nombre
                        );

                        params.put(
                                "identificacion",
                                documento
                        );

                        params.put(
                                "telefono",
                                telefono
                        );

                        params.put(
                                "correo",
                                correo
                        );

                        params.put(
                                "password",
                                password
                        );

                        params.put(
                                "confirmarPassword",
                                confirmarPassword
                        );

                        return params;
                    }
                };


        // Agregar petición a Volley
        queue.add(request);
    }
}