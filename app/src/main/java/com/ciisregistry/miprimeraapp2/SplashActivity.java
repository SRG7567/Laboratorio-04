package com.ciisregistry.miprimeraapp2;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

/**
 * SplashActivity: Pantalla de bienvenida (Splash Screen) con temporizador.
 * Cumple con el requisito de mostrarse durante 3 a 5 segundos con una barra de progreso
 * antes de transferir el control a la pantalla principal (MainActivity).
 */
public class SplashActivity extends AppCompatActivity {

    private ProgressBar pgbProgreso;

    // Handler asociado al hilo principal (UI Thread).
    // Permite recibir mensajes desde un hilo secundario y actualizar la interfaz gráfica de forma segura.
    private Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            // Incrementa el avance de la barra de progreso con el valor recibido (msg.arg1)
            pgbProgreso.incrementProgressBy(msg.arg1);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Vinculación del ProgressBar del layout e inicialización en 0%
        pgbProgreso = findViewById(R.id.pgbProgreso);
        pgbProgreso.setProgress(0);

        // Hilo secundario para gestionar el temporizador sin bloquear ni congelar la interfaz de usuario
        Thread timer = new Thread() {
            @Override
            public void run() {
                super.run();
                try {
                    // 12 iteraciones de 250 ms = 3000 ms (3.0 segundos en total)
                    for (int i = 0; i < 12; i++) {
                        sleep(250); // Pausa de 250 milisegundos

                        // Creación y envío de un mensaje hacia el Handler para aumentar 10 unidades de progreso
                        Message msg = Message.obtain();
                        msg.arg1 = 10;
                        handler.sendMessage(msg);
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } finally {
                    // El bloque 'finally' garantiza que la transición ocurra al finalizar el ciclo
                    Intent abreVentanaPrincipal = new Intent();
                    abreVentanaPrincipal.setClassName("com.ciisregistry.miprimeraapp2","com.ciisregistry.miprimeraapp2.MainActivity");
                    startActivity(abreVentanaPrincipal);

                    // Destruye SplashActivity para retirarla de la pila de actividades (Back Stack)
                    // Así, si el usuario presiona "Atrás" en MainActivity, no regresará a la Splash Screen
                    finish();
                }
            }
        };

        // Inicia la ejecución del hilo temporizador
        timer.start();
    }
}
