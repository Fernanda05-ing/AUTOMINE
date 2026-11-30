# AUTOMINE móvil (Flutter)

App Android (8 o superior) para los trabajadores y el personal en la mina. Usa la misma API y los mismos
usuarios que la web.

## Pestañas según el rol

| Pestaña | Quién la ve | Qué hace |
|---|---|---|
| **Mis pagos** | Trabajadores | Nóminas, desprendible PDF y consignaciones |
| **Certificados** | Trabajadores | Certificados laborales en PDF |
| **Turnos** | Trabajadores | Turnos asignados |
| **Novedades** | Trabajadores | **Vacaciones** (saldo, solicitud con fechas calculadas, mis prestaciones) e **Incapacidades** (registrar con foto o PDF del certificado, corregir si la rechazan) |
| **Asistencia** | SG-SST (SISO) | Marcar **entrada y salida con reconocimiento facial**, registrar rostros con la autorización del trabajador (Ley 1581), marcación manual con motivo |
| **Inspección** | SG-SST, supervisor, almacenista | Inspecciones preoperacionales con lista de chequeo y fotos de las fallas |
| **Producción** | Supervisor, gerente | Registro y reporte diario de producción |
| **Mensajes** | Todos | Chat interno con contador de no leídos, llamada y WhatsApp para lo urgente |

El **perfil** (ícono arriba a la derecha) muestra los datos, permite registrar el **celular de contacto** y
cambiar la contraseña. Al primer ingreso con contraseña temporal la app obliga a cambiarla.

## Reconocimiento facial

- La SISO toma la foto con la cámara; **ML Kit** (Google) detecta el rostro en el celular, sin internet.
- La plantilla es una huella geométrica de los puntos del rostro (`lib/facial.dart`, versión `geo-v1`)
  normalizada respecto a los ojos. Se compara con los rostros registrados y la SISO confirma viendo la foto
  tomada junto a la registrada. Si la similitud es baja la marcación queda como *verificación manual*.
- **Sin conexión:** los rostros se guardan en el celular y las marcaciones se acumulan y se envían solas al
  recuperar la señal, sin duplicarse (`lib/asistencia_local.dart`).
- El umbral de coincidencia se ajusta en la web: *Administración > Parámetros > `UMBRAL_ROSTRO`* (0,80).
- No es un reloj biométrico certificado: conviene calibrar el umbral con trabajadores reales.

## Compilar

```powershell
flutter pub get
flutter build apk --release --dart-define=API_URL=https://automine-ten.vercel.app
```

| `--dart-define` | Para qué |
|---|---|
| `API_URL` | Dirección del servidor. Sin ella apunta a `http://10.0.2.2:8081` (API local vista desde el emulador). En la red WiFi local use `http://IP-DEL-COMPUTADOR:8081` |
| `FCM_API_KEY`, `FCM_APP_ID`, `FCM_SENDER_ID`, `FCM_PROJECT_ID` | Opcionales: notificaciones push con Firebase. Sin ellas la app funciona sin push |

El APK queda en `build/app/outputs/flutter-apk/app-release.apk` (unos 80 MB por el modelo de detección
facial). Para instalarlo en un celular: súbalo a Google Drive o cópielo por USB, ábralo y permita
"instalar apps desconocidas".

## Estructura

```
lib/
  main.dart               Arranque y sesión
  api.dart                Cliente de la API (token cifrado, subida y descarga de archivos)
  ui.dart                 Tema, colores y componentes comunes
  facial.dart             Detección y plantilla facial (ML Kit)
  asistencia_local.dart   Rostros y marcaciones guardados sin conexión
  push.dart               Notificaciones push (Firebase, opcional)
  screens/                login, inicio, pagos, vacaciones, incapacidades, asistencia, rostro,
                          inspecciones, produccion, chat, perfil
assets/logo.png           Logo
```
