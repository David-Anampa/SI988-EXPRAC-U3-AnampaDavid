# SITRA-Luz — Examen Práctico Unidad III (SI-988 Soluciones Móviles II)

- **Estudiante:** Anampa Pancca, David Jordan (`2022074268`)
- **Tipo de Examen asignado:** **Tipo 3 — Compilación, firma y publicación del artefacto**
- **Repositorio:** https://github.com/David-Anampa/SI988-EXPRAC-U3-AnampaDavid.git
- **Stack:** Flutter `3.35.6` (Dart `3.9.2`), Supabase (PostgreSQL/Auth/RLS/Vault), Firebase Cloud Messaging (FCM), Google ML Kit y Google Gemini Vision API.

## Workflows creados

- [`.github/workflows/build.yml`](.github/workflows/build.yml):
  - Se dispara automáticamente en `push` y `pull_request` hacia `main`, así como en etiquetas `v*.*.*`.
  - Job **`test`**: ejecuta `flutter pub get`, `flutter analyze` y `flutter test` en `ubuntu-latest`.
  - Job **`build`** (`needs: test`): solo se ejecuta si `test` termina en verde; compila `flutter build apk --release` y `flutter build appbundle --release`, y publica ambos archivos como artefacto `app-<versión>-<número de ejecución>` con retención de `7` días.

## Lista de cambios y archivos afectados

### Ítem 1 — Compilación condicionada a pruebas en verde
- `.github/workflows/build.yml`: creación del pipeline CI/CD con jobs `test` y `build` (`needs: test`) y carga de artefactos APK + AAB.
- `.gitignore`: exclusión explícita de carpetas de compilación (`build/`, `.dart_tool/`, `.gradle/`) y archivos sensibles (`*.jks`, `*.keystore`, `key.properties`, `google-services.json`).
- `app/android/app/build.gradle.kts`: aplicación condicional del plugin `com.google.gms.google-services` cuando `google-services.json` está presente, permitiendo compilar en `ubuntu-latest` sin subir secretos al repositorio.
- `app/test/widget_test.dart`, `app/test/fichas_sprint7_test.dart` y `app/test/pedidos_flow_test.dart`: actualización de expectativas de pruebas para alinearlas con los cambios reales de `LoginView`, `FichaValidadores` y `SelectorCatalogo` del Sprint 8 sin omitir ni desactivar pruebas.
