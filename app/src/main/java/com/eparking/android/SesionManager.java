package com.eparking.android;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SesionManager {

    public static void confirmarCierreSesion(Activity activity) {

        new MaterialAlertDialogBuilder(activity)
                .setTitle("Cerrar sesión")
                .setMessage(
                        "¿Estás seguro de que deseas salir de tu cuenta?"
                )
                .setNegativeButton("Cancelar", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setPositiveButton("Sí, salir", (dialog, which) -> {

                    // Eliminar los datos de la sesión actual.
                    activity.getSharedPreferences(
                            "EPARKING_SESSION",
                            Activity.MODE_PRIVATE
                    ).edit().clear().apply();

                    Toast.makeText(
                            activity,
                            "Sesión cerrada correctamente",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Regresar al inicio de sesión.
                    Intent intent = new Intent(
                            activity,
                            MainActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    activity.startActivity(intent);
                })
                .show();
    }
}