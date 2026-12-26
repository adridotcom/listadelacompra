# Lista de la compra

Aplicación Android sencilla para crear una lista de alimentos, cambiar sus nombres,
eliminarlos y marcar qué queda por comprar. Los alimentos marcados se muestran
primero; al desmarcar uno, pasa debajo de los que aún quedan por comprar.
La interfaz usa tema oscuro. Toca el nombre de un alimento para marcarlo o
desmarcarlo; el fondo de la fila indica su estado. Los iconos de cada fila permiten
editar o eliminar el alimento.

La lista se guarda localmente en el dispositivo y se conserva al cerrar la app.

## Abrir y ejecutar

Abre este proyecto en Android Studio y ejecútalo en un dispositivo o emulador
Android (mínimo Android 6.0 / API 23). También puedes compilarlo desde la raíz con
Gradle instalado y el Android SDK configurado:

```text
gradle assembleDebug
```