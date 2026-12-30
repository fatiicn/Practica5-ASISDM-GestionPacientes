# Práctica 5 — Gestión de pacientes ampliada (Android + Firebase)

Proyecto ampliado a partir del proyecto **FirebaseMasterPacientes** suministrado en la asignatura Aplicaciones para Sistemas de Información Sanitaria y Dispositivos Móviles. **No es una aplicación clínica real**, sino una demostración académica con pacientes **ficticios**.

## Funcionalidades

**Del profesor (conservadas):** generar un paciente aleatorio, buscar por identificador, visualizar nombre/apellidos/grupo sanguíneo y persistir datos con Firebase Realtime Database.

**Añadidas:**
1. Alta manual desde un formulario, con validaciones y protección frente a ID duplicado.
2. Edición de nombre, apellidos y grupo sanguíneo, sincronizada con Firebase.
3. Eliminación con confirmación y actualización de índices de grupo.
4. Listado de pacientes y acceso a sus fichas.

## Primer arranque: configurar Firebase propio

El ZIP **deliberadamente no incluye** `app/google-services.json`: el original apuntaba a un proyecto remoto del docente. **No utilizar la base de datos del profesor ni subir su configuración a GitHub.**

1. Accede a https://console.firebase.google.com/ y crea un proyecto de Firebase **tuyo** (por ejemplo, `pacientes-practica5`).
2. Añade una **aplicación Android** con nombre de paquete exactamente `com.example.conexionrealtimedatabase`.
3. Descarga el archivo `google-services.json` desde la configuración del proyecto y cópialo en la carpeta `app/` del proyecto Android. **No lo subas a un repositorio público**; está incluido en `.gitignore`.
4. En **Build > Authentication > Sign-in method**, habilita el proveedor **Anónimo**.
5. En **Build > Realtime Database**, crea una base de datos y usa las **reglas de desarrollo** indicadas abajo. No introducir datos reales.
6. Abre la carpeta `PacientesAmpliada` desde Android Studio (File > Open). Deja que Gradle descargue dependencias. Se requiere JDK 17 o compatible, el SDK de Android API 35 y acceso a Internet.
7. Ejecuta sobre un emulador Android (API >= 26) o un teléfono conectado. Debe mostrar `Conectado · base de datos de pruebas` antes de activar los botones.

### Reglas Firebase Realtime Database para esta práctica

Pega en **Realtime Database > Rules** y publica:

```json
{
  "rules": {
    "usuarios": {
      "$uid": {
        ".read": "auth != null && auth.uid === $uid",
        ".write": "auth != null && auth.uid === $uid"
      }
    }
  }
}
```

La aplicación usa el inicio de sesión **anónimo** y guarda cada conjunto de pacientes bajo `usuarios/<uid>/Pacientes`. Así cada instalación/usuario ve solo sus propias pruebas. **No es seguridad adecuada para datos sanitarios reales**: faltan autenticación nominal, autorización clínica, trazabilidad, etc. No usar datos de pacientes auténticos.

Si la autenticación falla, revisa que descargaste `google-services.json` del proyecto correcto, que habilitaste el proveedor Anónimo, que creaste Realtime Database y que el dispositivo tiene Internet. Revisa también que las reglas estén publicadas.

## Prueba funcional sugerida (capturas y vídeo)

1. Abre la app y crea un paciente aleatorio. Busca su identificador desde la pantalla principal: comprueba que funciona la base original.
2. En **Registrar paciente**, crea `DEMO001` / `Lucía` / `Prueba García` / `A+`. Captura el formulario y luego la confirmación.
3. Abre **Listado** y pulsa `DEMO001`; captura la ficha.
4. Edita `Lucía` por `Lucía María` y `A+` por `0-`. Guarda. En el listado/ficha deben verse los cambios. Captura.
5. Pulsa **Eliminar**, confirma y comprueba que desaparece del listado. Captura.
6. Opcional: revisa el árbol `usuarios/$uid/Pacientes` en la consola de Firebase sin divulgar identificadores reales ni credenciales.

## Estructura principal

- `MainActivity`: menú principal, búsqueda y creación aleatoria.
- `NuevoActivity`: **nueva** alta manual.
- `ListaActivity`: **nuevo** listado.
- `BuscaActivity`: ficha y nuevos botones de edición/eliminación.
- `EditarActivity`: **nuevo** formulario de edición.
- `Paciente`: modelo del objeto Firebase.
- `RepositorioPacientes`: **nuevo**, mantiene la escritura, edición y borrado en los nodos `Pacientes` y `Grupos` de forma conjunta.

## Compatibilidad y límites de verificación

El proyecto original venía con Gradle 7.0.2 / AGP 7.0.3 / SDK 30. Esta copia actualiza a Gradle 8.7 / AGP 8.6.1 / SDK 35 y Java 17 para Android Studio reciente. **El ZIP ha sido revisado estáticamente, pero no se ha compilado ni ejecutado en un emulador** en el entorno de creación: comprueba la sincronización de Gradle y la ejecución en tu equipo antes de la entrega.
