# LibreExplorer

Explorador de archivos para Android, libre y sin anuncios. Todo en una sola app: sin plugins, sin funciones bloqueadas y sin depender de aplicaciones externas.

LibreExplorer es un fork no oficial de [Amaze File Manager](https://github.com/TeamAmaze/AmazeFileManager), de TeamAmaze, distribuido bajo la licencia GPL-3.0-or-later. El código original y sus autores conservan todo el crédito; este fork mantiene la misma licencia y el código fuente público.

## Qué hace

- Explorador con pestañas, temas claro/oscuro/negro y administrador de aplicaciones.
- Acceso a almacenamiento interno, SD y USB OTG.
- Servidores SMB, SFTP/SCP y FTP, y servidor FTP propio.
- Comprimidos: ver y extraer ZIP, 7z, RAR, TAR, TAR.GZ, TAR.BZ2, TAR.XZ, GZ, BZ2 y XZ, con soporte de contraseñas en ZIP.
- Cifrado de archivos, papelera, marcadores, historial y búsqueda.

## Cambios respecto a Amaze

- Sin Amaze File Utilities: nada de redirigir a otra app para Wi-Fi P2P, análisis de almacenamiento ni apertura de audio, video, imágenes, DOCX o PDF.
- Sin Amaze Cloud: Google Drive, Dropbox, OneDrive y Box ya no dependen de un plugin de pago; SMB, SFTP/SCP y FTP siguen dentro de la app.
- RAR disponible para todos, sin flavor de Play Store.
- Sin Rust ni NDK: el proyecto compila solo con Gradle, Kotlin y Java.
- Un solo flavor, sin billing de Google Play ni donaciones dentro de la app.
- Nombre y paquete propios (`com.libreexplorer.app`), para instalar junto al Amaze original.

## Compilar

Requiere JDK 21 y el SDK de Android (compileSdk 36, minSdk 23).

```bash
./gradlew assembleRelease
```

También se puede compilar la variante release en el teléfono con Code on the Go. Sin `signing.properties`, el APK release queda sin firmar.

## Licencia

GPL-3.0-or-later, igual que Amaze File Manager. Consulta el archivo de licencia del repositorio.
