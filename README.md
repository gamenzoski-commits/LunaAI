# Luna AI — proyecto inicial Android

Proyecto inicial Kotlin para Android 15 (minSdk 26, targetSdk 35). Incluye:
- Actividad de configuración.
- Servicio en primer plano con notificación persistente.
- Burbuja superpuesta movible.
- Panel flotante básico.
- Voz femenina/español mediante el motor TTS instalado en Android.

## Estado importante

Esta es una **base inicial**, no una app terminada con IA conectada. El chat todavía muestra un mensaje de configuración. No contiene una clave API ni debe contenerla.

## Cómo compilar el APK desde el celular usando GitHub Actions

1. Crea una cuenta en https://github.com/ si no tienes una.
2. En GitHub, crea un repositorio nuevo llamado `LunaAI`.
3. Descomprime este ZIP y sube **todo el contenido** del proyecto al repositorio (incluida la carpeta `.github`).
4. Abre la pestaña **Actions** del repositorio.
5. Selecciona **Build Luna AI APK** y pulsa **Run workflow**.
6. Cuando termine correctamente, abre la ejecución y descarga el artefacto `LunaAI-debug`.
7. Descomprime el artefacto y abre `app-debug.apk` en tu Android. Permite instalar desde esa fuente si Android lo solicita.
8. Abre Luna AI, concede el permiso de mostrar sobre otras aplicaciones y pulsa Activar Luna.

## Conectar IA real de forma segura

No pegues una clave de OpenAI dentro de la app, en GitHub ni en este repositorio. La app Android debe llamar a TU backend HTTPS; el backend guarda la clave como secreto y llama a la API de OpenAI.

Contrato recomendado para el backend:
- `POST https://TU-SERVIDOR/chat`
- JSON de entrada: `{"message":"Hola Luna"}`
- JSON de salida: `{"reply":"¡Hola! ¿Cómo estás?"}`

Después hay que reemplazar el manejador provisional del botón Enviar en `FloatingService.kt` por una petición HTTPS a ese endpoint. Añade autenticación de usuario y límites de uso en el servidor antes de publicar.

## Permisos y notas

- La burbuja requiere que el usuario conceda manualmente el permiso especial de superposición.
- Android puede limitar superposiciones en ciertas pantallas o juegos.
- El servicio usa una notificación persistente mientras está activo.
- La voz usa el motor de texto a voz configurado en Android; instala/selecciona una voz española femenina en Ajustes > Accesibilidad o Texto a voz, si el motor ofrece esa opción.
- Este proyecto es una plantilla de desarrollo; no está probado en tu modelo concreto de teléfono.
