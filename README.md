# SITRA-Luz — Examen Práctico Unidad III (SI-988 Soluciones Móviles II)

- **Estudiante:** Anampa Pancca, David Jordan (`2022074268`)
- **Tipo de Examen asignado:** **Tipo 3 — Compilación, firma y publicación del artefacto**
- **Repositorio:** https://github.com/David-Anampa/SI988-EXPRAC-U3-AnampaDavid.git
- **Stack:** Flutter `3.35.6` (Dart `3.9.2`), Supabase (PostgreSQL/Auth/RLS/Vault), Firebase Cloud Messaging (FCM), Google ML Kit y Google Gemini Vision API.

## Workflows creados

- [`.github/workflows/build.yml`](.github/workflows/build.yml):
  - Se dispara automáticamente en `push` y `pull_request` hacia `main`, así como en etiquetas `v*.*.*`.
  - Job **`test`**: ejecuta `flutter pub get`, `flutter analyze` y `flutter test` en `ubuntu-latest`.
  - Job **`build`** (`needs: test`): reconstruye el keystore temporal desde `KEYSTORE_BASE64`, compila `flutter build apk --release` y `flutter build appbundle --release` leyendo credenciales desde variables de entorno, verifica la firma con `apksigner verify --print-certs` (fallando si detecta `CN=Android Debug`), limpia el keystore temporal y publica el artefacto `app-<versión>-<número de ejecución>` con retención de `7` días.

## Secretos configurados en GitHub Actions

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

## Lista de cambios y archivos afectados

### Ítem 1 — Compilación condicionada a pruebas en verde
- `.github/workflows/build.yml`: creación del pipeline CI/CD con jobs `test` y `build` (`needs: test`) y carga de artefactos APK + AAB.
- `.gitignore`: exclusión explícita de carpetas de compilación (`build/`, `.dart_tool/`, `.gradle/`) y archivos sensibles (`*.jks`, `*.keystore`, `key.properties`, `google-services.json`).
- `app/android/app/build.gradle.kts`: aplicación condicional del plugin `com.google.gms.google-services` cuando `google-services.json` está presente.
- `app/test/widget_test.dart`, `app/test/fichas_sprint7_test.dart` y `app/test/pedidos_flow_test.dart`: actualización de pruebas al estado actual del Sprint 8 sin omitir ni desactivar pruebas.

### Ítem 2 — Firma del artefacto con GitHub Secrets y verificación con `apksigner`
- `app/android/app/build.gradle.kts`: lectura de la configuración de firma `release` desde variables de entorno (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) con respaldo local a `key.properties`.
- `.gitignore`: exclusión explícita en raíz de `*.jks`, `*.keystore` y `key.properties`.
- `.github/workflows/build.yml`: decodificación temporal de `KEYSTORE_BASE64` en `$RUNNER_TEMP/upload-keystore.jks`, compilación firmada, verificación estricta con `apksigner verify --print-certs` rechazando `CN=Android Debug` y limpieza del keystore temporal.

### Ítem 3 — Numeración automática de versión (`versionName`) y compilación (`versionCode`)
- `.github/workflows/build.yml`: cálculo automático de `versionName` (desde etiqueta `v*.*.*` quitando la `v`, o desde `pubspec.yaml` en pushes/PRs) y `versionCode` igual a `github.run_number`, pasados mediante `--build-name` y `--build-number`.
- `app/pubspec.yaml`: dependencia `package_info_plus` para lectura de versión en tiempo de ejecución.
- `app/lib/features/acerca_de/presentation/views/acerca_de_view.dart`, `app/lib/core/routes/app_router.dart`, `app/lib/features/auth/presentation/views/login_view.dart` y `app/lib/core/widgets/sitra_app_bar.dart`: pantalla **Acerca de SITRA-Luz** (`/acerca-de`) accesible desde login y desde la barra superior autenticada.
- `app/test/acerca_de_view_test.dart`: prueba de widget que verifica la visualización dinámica de `versionName` y `buildNumber`.
