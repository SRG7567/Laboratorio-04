# Laboratorio 04: Cliente de Correo y Pantalla de Splash

**Aplicación Android en Java desarrollada con Android Studio**  
*Módulo:* `app/src/main` | *Paquete:* `com.ciisregistry.miprimeraapp2`

---

## Datos de Identificación
- **Institución / Curso:** Universidad Popular Autónoma del Estado de Puebla / Programación de Dispositivos Móviles
- **Profesor:** Roberto Salazar Márquez
- **Estudiante(s) / Equipo:** Salvador Rosales González
- **Empresa Ficticia:** CIIS Registry

---

## 1. Descripción General del Proyecto
Esta aplicación móvil complementa los trabajos previos de diseño de interfaces, integrando una arquitectura de dos pantallas:
1. **Pantalla de Bienvenida (Splash Screen):** Muestra el logo corporativo de la empresa ficticia junto con una barra de progreso animada durante un periodo controlado de 3 segundos al iniciar la app.
2. **Cliente de Correo Electrónico (MainActivity):** Formulario para la captura de correos electrónicos con validación sintáctica rigurosa y despacho automático mediante un **Intent implícito** del sistema hacia aplicaciones de correo reales (Gmail, Outlook, etc.).

---

## 2. Implementación de la Pantalla de Splash (`SplashActivity`)

### 2.1. Arquitectura de Hilos y Concurrencia
Para cumplir el requisito de mostrar la pantalla durante **3 a 5 segundos** sin congelar la interfaz de usuario (evitando errores del tipo *Application Not Responding* - ANR), se implementó un modelo concurrente basado en:
- **`Thread` Secundario:** Gestiona el paso del tiempo mediante llamadas periódicas a `sleep(250)`.
- **`Handler` en el Hilo Principal:** Asociado a `Looper.getMainLooper()`. Recibe mensajes (`Message`) emitidos por el hilo secundario para actualizar de forma segura el componente visual `pgbProgreso` (`incrementProgressBy(10)`).

```java
// Hilo secundario para el temporizador y progreso
Thread timer = new Thread() {
    @Override
    public void run() {
        try {
            for (int i = 0; i < 12; i++) {
                sleep(250);
                Message msg = Message.obtain();
                msg.arg1 = 10;
                handler.sendMessage(msg);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            Intent abreVentanaPrincipal = new Intent();
            abreVentanaPrincipal.setClassName("com.ciisregistry.miprimeraapp2",
                    "com.ciisregistry.miprimeraapp2.MainActivity");
            startActivity(abreVentanaPrincipal);
            finish(); // Destruye SplashActivity
        }
    }
};
timer.start();
```

### 2.2. Gestión del Ciclo de Vida y Back Stack
- **Destrucción con `finish()`:** Una vez completados los 3 segundos y despachada la navegación hacia `MainActivity`, se invoca inmediatamente `finish()`. Esto destruye `SplashActivity` de la pila de actividades (*Back Stack*), garantizando que si el usuario presiona el botón "Atrás" en el formulario de correo, el sistema cierre la aplicación en lugar de volver a mostrar la pantalla de bienvenida.
- **Configuración en `AndroidManifest.xml`:**  
  Se declaró `SplashActivity` con `android:exported="true"` y se le asignó el filtro `<intent-filter>` con las categorías `android.intent.action.MAIN` y `android.intent.category.LAUNCHER`. A su vez, `MainActivity` se protegió con `android:exported="false"`.

---

## 3. Formulario y Lógica de Validación (`MainActivity`)

### 3.1. Captura y Normalización de Entrada
Se capturan los campos `De`, `Para`, `Asunto`, `Mensaje`, `CC` y `CCo` aplicando `.trim()` a fin de descartar espacios en blanco accidentales que pudieran burlar la validación.

### 3.2. Validación Simultánea y Patrón de Bandera (`valido`)
A diferencia de un flujo que se detiene con el primer error, se implementó una bandera booleana (`boolean valido = true;`). Esto permite que el sistema analice la totalidad del formulario en una sola pasada:
- **Campos Obligatorios:** `De`, `Para`, `Asunto` y `Mensaje` se comprueban con `.isEmpty()`.
- **Formato Sintáctico de Correo:** Se valida que los correos cumplan el estándar RFC mediante la utilidad nativa de Android:
  ```java
  Patterns.EMAIL_ADDRESS.matcher(email).matches()
  ```
- **Campos Opcionales (`CC` y `CCo`):** No son requeridos, pero en caso de que el usuario ingrese datos, se valida que posean estructura de correo válida.
- **Feedback Visual:** Si un campo falla, se activa `.setError("Mensaje...")` destacando con un icono rojo y globo explicativo cada entrada inválida simultáneamente.

### 3.3. Botón Cancelar (Limpieza y Reseteo)
Al presionar el botón Cancelar:
- Se borra el contenido de todos los campos con `.getText().clear()`.
- Se remueven todos los estados y tooltips de error con `campo.setError(null)`.
- Se devuelve el foco al primer campo (`edtDe.requestFocus()`).

---

## 4. Implementación del Intent de Envío de Correo

### 4.1. Concepto y Configuración del Intent Implícito
El envío no requiere crear un cliente SMTP propio; en su lugar, se aprovecha el ecosistema de Android mediante un **Intent Implícito** que solicita la acción del sistema operativo:

1. **Acción:** `Intent.ACTION_SEND` (comunicación inter-aplicaciones).
2. **Tipo MIME:** `intentCorreo.setType("message/rfc822")` (específico para mensajes de correo electrónico según la especificación del laboratorio).
3. **Manejo de Destinatarios (Arreglos de Cadenas):**
   Las constantes `Intent.EXTRA_EMAIL`, `Intent.EXTRA_CC` e `Intent.EXTRA_BCC` exigen obligatoriamente arreglos de tipo `String[]`. Pasar cadenas simples ocasionaría que los clientes receptores ignoren los destinatarios.
   ```java
   intentCorreo.putExtra(Intent.EXTRA_EMAIL, new String[]{para});
   if (!cc.isEmpty())  intentCorreo.putExtra(Intent.EXTRA_CC, new String[]{cc});
   if (!cco.isEmpty()) intentCorreo.putExtra(Intent.EXTRA_BCC, new String[]{cco});
   ```
4. **Asunto y Cuerpo:** Añadidos mediante `Intent.EXTRA_SUBJECT` e `Intent.EXTRA_TEXT`.

### 4.2. Selector de Aplicaciones (`createChooser`)
Para ofrecer la mejor experiencia de usuario y permitirle decidir con qué cuenta o aplicación despachar el correo (Gmail, Outlook, Yahoo Mail, etc.), el Intent se envuelve mediante:
```java
Intent selector = Intent.createChooser(intentCorreo, "Enviar con:");
```

### 4.3. Tolerancia a Fallos y Prevención de Crashes (`ActivityNotFoundException`)
Si el dispositivo de prueba no tiene configurada ninguna aplicación capaz de responder a la acción `ACTION_SEND` con tipo `message/rfc822`, el sistema operativo lanzaría una excepción `ActivityNotFoundException` provocando el cierre forzado de la app. 

Para garantizar **cero cierres inesperados**, el lanzamiento se encapsuló en un bloque defensivo `try - catch`:

```java
try {
    Intent selector = Intent.createChooser(intentCorreo, "Enviar con:");
    startActivity(selector);
} catch (ActivityNotFoundException e) {
    Toast.makeText(MainActivity.this, 
            "No se encontraron aplicaciones de correo instaladas.", 
            Toast.LENGTH_SHORT).show();
}
```

---

## 5. Consideraciones de Ejecución y Pruebas
- **Pruebas en Dispositivos Reales:** Es altamente recomendable ejecutar en un terminal físico con una cuenta de correo (Gmail/Outlook) previamente sincronizada, dado que ciertos emuladores virtuales básicos no incluyen aplicaciones cliente de correo configuradas de fábrica.
- **Comportamiento con Aplicaciones de Mensajería:** En versiones modernas de Android, algunas aplicaciones sociales (como WhatsApp) tienen filtros muy amplios para `ACTION_SEND`, por lo que pueden aparecer en la lista del selector. No obstante, al elegir un cliente de correo formal (Gmail/Outlook), todos los campos (destinatario, asunto, cuerpo, copias) se transfieren de manera inmediata y exacta.

---

## 6. Conclusión
La aplicación satisface el 100% de los requerimientos específicos, medibles y de robustez estipulados en el Laboratorio 04, implementando buenas prácticas de arquitectura Android: concurrencia no bloqueante en hilo secundario, protección del Back Stack, validación defensiva en formularios y comunicación desacoplada mediante Intents.
