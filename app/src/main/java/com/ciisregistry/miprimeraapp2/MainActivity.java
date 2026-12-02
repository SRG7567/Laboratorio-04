package com.ciisregistry.miprimeraapp2;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity: Gestiona el formulario de redacción de correo electrónico.
 * Realiza la captura y validación de campos, y despacha un Intent implícito
 * (ACTION_SEND) con tipo MIME message/rfc822 hacia clientes de correo instalados.
 */
public class MainActivity extends AppCompatActivity {

    // Declaración de los componentes de la interfaz de usuario
    private EditText edtDe;
    private EditText edtPara;
    private EditText edtCC;
    private EditText edtCCo;
    private EditText edtAsunto;
    private EditText edtMensaje;
    private Button btnAceptar;
    private Button btnCancelar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Enlace de las variables de control con las vistas definidas en activity_main.xml mediante su ID
        edtDe = findViewById(R.id.edtDe);
        edtPara = findViewById(R.id.edtPara);
        edtCC = findViewById(R.id.edtCC);
        edtCCo = findViewById(R.id.edtCCo);
        edtAsunto = findViewById(R.id.edtAsunto);
        edtMensaje = findViewById(R.id.edtMensaje);
        btnAceptar = findViewById(R.id.btnAceptar);
        btnCancelar = findViewById(R.id.btnCancelar);

        // Evento de clic: Botón Aceptar (Validación y Envío del Correo)
        btnAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Obtención del contenido de cada caja de texto eliminando espacios en blanco en extremos (.trim())
                String de = edtDe.getText().toString().trim();
                String para = edtPara.getText().toString().trim();
                String asunto = edtAsunto.getText().toString().trim();
                String mensaje = edtMensaje.getText().toString().trim();
                String cc = edtCC.getText().toString().trim();
                String cco = edtCCo.getText().toString().trim();

                // Bandera de control para validar todos los campos y marcar los errores simultáneamente
                boolean valido = true;

                // 1. Validación de campo "De" (Remitente): Obligatorio y con formato de correo válido
                if (de.isEmpty()) {
                    edtDe.setError("Este campo es obligatorio");
                    valido = false;
                } else if (!Patterns.EMAIL_ADDRESS.matcher(de).matches()) {
                    edtDe.setError("Ingrese un correo electrónico válido");
                    valido = false;
                }

                // 2. Validación de campo "Para" (Destinatario): Obligatorio y con formato de correo válido
                if (para.isEmpty()) {
                    edtPara.setError("Este campo es obligatorio");
                    valido = false;
                } else if (!Patterns.EMAIL_ADDRESS.matcher(para).matches()) {
                    edtPara.setError("Ingrese un correo electrónico válido");
                    valido = false;
                }

                // 3. Validación de campo "Asunto": Obligatorio
                if (asunto.isEmpty()) {
                    edtAsunto.setError("Este campo es obligatorio");
                    valido = false;
                }

                // 4. Validación de campo "Mensaje": Obligatorio
                if (mensaje.isEmpty()) {
                    edtMensaje.setError("Este campo es obligatorio");
                    valido = false;
                }

                // 5. Validación opcional de "CC": Si contiene texto, debe tener formato de correo válido
                if (!cc.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(cc).matches()) {
                    edtCC.setError("Ingrese un correo electrónico válido");
                    valido = false;
                }

                // 6. Validación opcional de "CCo": Si contiene texto, debe tener formato de correo válido
                if (!cco.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(cco).matches()) {
                    edtCCo.setError("Ingrese un correo electrónico válido");
                    valido = false;
                }

                // Si al menos una validación falló, se detiene la ejecución para que el usuario corrija los datos
                if (!valido) {
                    return;
                }

                // Construcción del Intent Implícito para el envío del correo
                Intent intentCorreo = new Intent(Intent.ACTION_SEND);

                // Configuración del tipo MIME estándar RFC 822 para correos electrónicos
                intentCorreo.setType("message/rfc822");

                // EXTRA_EMAIL, EXTRA_CC y EXTRA_BCC esperan un arreglo de cadenas (String[])
                intentCorreo.putExtra(Intent.EXTRA_EMAIL, new String[]{para});

                if (!cc.isEmpty()) {
                    intentCorreo.putExtra(Intent.EXTRA_CC, new String[]{cc});
                }
                if (!cco.isEmpty()) {
                    intentCorreo.putExtra(Intent.EXTRA_BCC, new String[]{cco});
                }

                // Inclusión del asunto y del texto/cuerpo del correo
                intentCorreo.putExtra(Intent.EXTRA_SUBJECT, asunto);
                intentCorreo.putExtra(Intent.EXTRA_TEXT, mensaje);

                // Despacho del Intent protegido con try-catch para prevenir cierres inesperados (crashes)
                // si el dispositivo no cuenta con clientes de correo configurados
                try {
                    // createChooser permite al usuario seleccionar qué app de correo utilizar (Gmail, Outlook, etc.)
                    Intent selector = Intent.createChooser(intentCorreo, "Enviar con:");
                    startActivity(selector);
                } catch (ActivityNotFoundException e) {
                    // Notificación amigable en caso de que ninguna aplicación instalada pueda manejar el Intent
                    Toast.makeText(MainActivity.this, "No se encontraron aplicaciones de correo instaladas.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Evento de clic: Botón Cancelar (Limpieza y Reseteo del Formulario)
        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Borra el contenido de texto de cada campo
                edtDe.getText().clear(); // Si se le da clic a "Cancelar", la app borra todo lo que se haya escrito.
                edtPara.getText().clear();
                edtCC.getText().clear();
                edtCCo.getText().clear();
                edtAsunto.getText().clear();
                edtMensaje.getText().clear();

                // Elimina los iconos y mensajes rojos de error generados por setError()
                edtDe.setError(null);
                edtPara.setError(null);
                edtCC.setError(null);
                edtCCo.setError(null);
                edtAsunto.setError(null);
                edtMensaje.setError(null);

                // Redirige el cursor y el foco hacia el primer campo
                edtDe.requestFocus(); // Redirige hacia el primer campo.
            }
        });
    }
}
