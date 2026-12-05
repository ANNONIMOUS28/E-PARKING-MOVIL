package com.eparking.android;

import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NavegacionInferior {

    public static void configurar(
            AppCompatActivity activity,
            BottomNavigationView navigation,
            int itemSeleccionado
    ) {

        if (navigation == null) {
            return;
        }

        navigation.getMenu()
                .findItem(itemSeleccionado)
                .setChecked(true);

        navigation.setOnItemSelectedListener(item -> {

            Class<?> destino;
            int id = item.getItemId();

            if (id == R.id.nav_inicio) {

                destino = MenuActivity.class;

            } else if (id == R.id.nav_cupos) {

                destino = DisponibilidadActivity.class;

            } else if (id == R.id.nav_reservas) {

                destino = ReservasActivity.class;

            } else if (id == R.id.nav_perfil) {

                destino = PerfilActivity.class;

            } else {

                return false;
            }

            if (activity.getClass() == destino) {
                return true;
            }

            Intent intent = new Intent(activity, destino);

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            activity.startActivity(intent);

            if (!(activity instanceof MenuActivity)) {
                activity.finish();
            }

            return true;
        });
    }
}