# Publicar en Google Play

Dos cosas funcionan en la compu y fallan en la tienda: entrar con Google y el código reducido por ProGuard (R8). Esta lista evita las dos.

## 1. Las tres claves de "Continuar con Google"

Google solo deja entrar a apps firmadas con una clave que conoce. PupFocus se firma con una distinta según de dónde se instale:

| Se instala desde | Clave que la firma | Dónde se ve su huella |
| --- | --- | --- |
| Android Studio | La de pruebas, de cada compu | `./gradlew :androidApp:signingReport` |
| Un APK de release propio | La de subida, que creas tú | `./gradlew :androidApp:signingReport`, o `keytool -list -v -keystore archivo.jks` |
| Google Play | **La de Google**, que él crea y guarda | Play Console, en la firma de apps (App signing) |

Google Play quita tu firma y pone la suya. Por eso falla en la tienda aunque el APK de release funcione en tu teléfono.

- [x] Huella de pruebas en Firebase
- [ ] Crear la clave de subida y guardar una copia del archivo `.jks` y sus contraseñas fuera de la compu. No va en GitHub.
- [ ] Agregar en Firebase la SHA-1 y la SHA-256 de la clave de subida
- [ ] Subir la app a **Prueba interna** en Play Console
- [ ] En Play Console, abrir la firma de apps y copiar la SHA-1 y la SHA-256 de la **clave de firma de la app**, no la de subida
- [ ] Agregarlas en Firebase: Configuración del proyecto → Tus apps → Android → Agregar huella digital
- [ ] Descargar otra vez `google-services.json` y ponerlo en `androidApp/`

Si se usa otra compu para programar, su huella de pruebas también se agrega.

## 2. ProGuard (R8)

La versión de release quita el código y las imágenes que no se usan. Está activado en `androidApp/build.gradle.kts` y las reglas están en `androidApp/proguard-rules.pro`.

- Compose, Firebase, Google y kotlinx-serialization traen sus propias reglas. No hace falta copiarlas.
- Al agregar una librería o subir su versión, hay que probar la app en release, no solo en debug.
- Al compilar sale “An error occurred when parsing kotlin metadata”: el R8 de AGP 9.0.1 es anterior a Kotlin 2.4. La app compila y abre bien; el aviso debería quitarse al subir la versión de AGP.
- Los reportes de fallas salen legibles porque el App Bundle lleva dentro su `mapping.txt`.

## 3. Antes de publicar para todos

Instala la app **desde Google Play**, en la prueba interna, y revisa:

- [ ] Entrar con Google
- [ ] Crear cuenta con correo, cerrar sesión y volver a entrar
- [ ] "Tu cuenta" dice "Todo está guardado"
- [ ] Empezar una sesión, cerrar la app y volver: el tiempo es correcto
- [ ] Llegan los avisos con la pantalla bloqueada y sus botones funcionan
- [ ] Rincón, ropa y Progreso muestran sus imágenes
- [ ] Borrar la cuenta

## Si "Continuar con Google" falla en la tienda

1. Compara la huella de la clave de firma de Play Console con las que están en Firebase. Casi siempre es esto.
2. Espera unos minutos después de agregarla y vuelve a probar.
3. Conecta el teléfono y busca `PupFocus` en Logcat: ahí dice la razón que dio Google.
