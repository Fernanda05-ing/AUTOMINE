# AUTOMINE · Gestión minera integral

Plataforma para empresas mineras construida a partir de los documentos del proyecto (arquitectura,
servicios, historias de usuario y casos de uso). Cubre los 10 módulos originales (RF001 a RF050, reglas
RN001 a RN006) y las mejoras posteriores: chat interno, incapacidades, vacaciones y prestaciones sociales,
asistencia con reconocimiento facial, salud ocupacional, inspecciones preoperacionales, nómina electrónica
con estructura DIAN y despliegue gratuito en la nube.

**En línea (demostración):** https://automine-ten.vercel.app

| Componente | Tecnología | Carpeta |
|---|---|---|
| API REST | Spring Boot 3.5, Java 21, Spring Security + JWT, BCrypt, Flyway | `backend/` |
| Base de datos | MySQL 8 (local / servidor propio) o PostgreSQL (Supabase en la nube) | `backend/src/main/resources/db/migration/{mysql,postgresql}` |
| Archivos | Dentro de la base, o en un bucket privado de Supabase Storage | |
| Plataforma web | React 18 + Vite + TypeScript | `web/` |
| App móvil | Flutter, APK Android 8+, reconocimiento facial con ML Kit | `mobile/` |
| Correo | Gmail (SMTP directo, puente por Vercel o API de Brevo) | |
| Notificaciones push | Firebase Cloud Messaging (opcional) | |
| Reportes | PDF (OpenPDF), Excel (Apache POI) y XML de nómina electrónica | |

Documentos relacionados:

- [DESPLIEGUE-NUBE.md](DESPLIEGUE-NUBE.md): publicar gratis con Supabase + Render + Vercel (como está hoy).
- [DESPLIEGUE.md](DESPLIEGUE.md): servidor propio con Docker, MySQL, dominio y HTTPS.
- [docs/API.md](docs/API.md): las 180 rutas de la API por módulo.
- [mobile/README.md](mobile/README.md): la app móvil.

---

## Módulos

| Módulo | Requisitos | Qué hace |
|---|---|---|
| Seguridad y acceso | RF001-RF005 | Login JWT, inicio con Google, recuperación por correo, 8 roles, contraseña temporal obligatoria de cambiar, bloqueo tras 5 intentos, tokens revocados al salir, bitácora de accesos |
| Empleados | RF006-RF010 | Registro, edición, inactivación, historial laboral, contratos, documentos adjuntos, celular con WhatsApp (RN003, RN004) |
| Nómina | RF011-RF016 | Salario proporcional, horas extra, auxilio de transporte, salud, pensión, solidaridad, incapacidades y vacaciones del mes, desprendible PDF, historial (RN001) |
| Nómina electrónica | — | XML *NominaIndividual* con la estructura del anexo técnico DIAN (Res. 000013/2021) y CUNE, por trabajador o ZIP del mes. No se firma ni se envía |
| Consignaciones | RF017-RF021 | Registro individual o por lote, referencia bancaria, comprobante, aprobación solo por Contabilidad (RN002, RN005) |
| Certificados | RF022-RF025 | Certificado PDF con firma institucional, código de validación y página pública `/validar` (RN006) |
| Incapacidades | — | El trabajador la registra con el certificado de la EPS/ARL (PDF o foto); SG-SST o Talento Humano la aprueba o rechaza; se paga en la nómina (66,67 % / 50 % enfermedad general, 100 % ARL y licencias) |
| Vacaciones y prestaciones | — | Saldo de vacaciones (15 días hábiles por año), solicitud con festivos de Colombia, aprobación; prima, cesantías e intereses; liquidación final de contrato con indemnización (art. 64 CST) y PDF |
| Asistencia | — | La SISO marca entrada y salida con reconocimiento facial en el celular (también sin conexión); horas extra diurnas, nocturnas (desde las 7 p. m., Ley 2466/2025) y dominicales que pasan a la nómina |
| Inventario | RF026-RF030 | Productos, entradas, salidas, ajustes, kardex, costo promedio, alertas de stock, maquinaria y mantenimientos |
| Producción | RF031-RF035 | Toneladas por frente y turno, personal asignado, reporte diario, indicadores y cumplimiento de meta |
| SG-SST | RF036-RF040 | Accidentes, incidentes, entrega de EPP, capacitaciones con asistencia, matriz de riesgos |
| Salud ocupacional | — | Exámenes médicos (ingreso, periódico, retiro…) con concepto de aptitud y vencimiento; indicadores de la Res. 0312/2019 (frecuencia, severidad, mortalidad, ausentismo) |
| Inspecciones | — | Listas de chequeo preoperacionales por tipo de equipo con fotos; una falla crítica deja el equipo NO APTO y en mantenimiento |
| Contabilidad | RF041-RF045 | Ingresos, gastos, caja menor, balance general, estado de resultados |
| Reportes | RF046-RF050 | Exportación PDF y Excel, dashboard gerencial, informe mensual, KPI con variación mensual |
| Mensajes | — | Chat interno entre el personal y los trabajadores, con contador de no leídos y botón de WhatsApp para lo urgente |

Además: auditoría de todas las acciones (RNF005), API documentada en Swagger (RNF010), parámetros legales
editables con **fecha de vigencia** (cada nómina usa los del mes que liquida: salario mínimo y auxilio 2025/2026,
jornada de 42 h desde julio de 2026, recargo dominical de la Ley 2466) y diseño claro/oscuro.

### Roles

Los asigna el administrador en **Administración > Usuarios**. Si la persona es trabajadora, se vincula a su empleado.

| Rol | Qué hace |
|---|---|
| ADMIN | Todo, más usuarios, bitácora, auditoría, parámetros y vigencias |
| GERENTE | Dashboard, reportes, producción, indicadores y consulta de los demás módulos |
| CONTADOR | Nómina (**único que la aprueba**), consignaciones, prestaciones, contabilidad, XML DIAN, horas extra a la nómina |
| RRHH | Empleados, certificados, vacaciones, incapacidades, liquidación de retiro, exámenes médicos |
| SUPERVISOR | Producción y turnos, inspecciones, reporte de incidentes |
| SGSST | Asistencia facial (registra rostros y marca), accidentes, EPP, capacitaciones, riesgos, exámenes, incapacidades, inspecciones |
| ALMACENISTA | Inventario, maquinaria e inspecciones |
| EMPLEADO | Sus pagos, certificados, turnos, vacaciones, incapacidades y mensajes (web y app móvil) |

---

## Ejecutar en local

Requisitos: JDK 21+, Maven, Node 18+, MySQL 8 en `localhost:3306`.

**Desarrollo** (API en 8081 y web con recarga en 5173):

```powershell
powershell -ExecutionPolicy Bypass -File scripts\iniciar-local.ps1 -Demo
```

**Despliegue local** (compila la web dentro de la API y la deja en http://localhost:8081 y en la red WiFi):

```powershell
powershell -ExecutionPolicy Bypass -File scripts\desplegar-local.ps1
```

Este script verifica la contraseña de MySQL antes de compilar, envía los correos siempre desde
**autominesas@gmail.com** (pide la contraseña de aplicación una sola vez y la guarda cifrada con Windows en
`%LOCALAPPDATA%\AUTOMINE`) y recuerda el ID de cliente de Google. `-SinCompilar` arranca sin recompilar;
`-OlvidarCorreo` borra lo guardado. Para detener: `scripts\detener-local.ps1` o Ctrl+C.

Usuarios (contraseña = `ADMIN_PASSWORD`, por defecto `Automine2026*`): `admin@`, y con datos demo también
`gerente@`, `contador@`, `rrhh@`, `supervisor@`, `sgsst@`, `almacen@`, `empleado@` (todos `@automine.co`).

Documentación de la API: http://localhost:8081/AutomineApi/swagger-ui.html

### Pruebas

```powershell
cd backend; mvn test
```

46 pruebas automáticas: cálculo de nómina, reglas RN001 a RN006, permisos por rol, alcance del empleado,
incapacidades, vacaciones y prestaciones, asistencia y horas extra, salud e inspecciones, parámetros por
vigencia y XML DIAN, correo por Brevo, archivos en Supabase Storage (servidor simulado) y **la API completa
sobre PostgreSQL real** (embebido, sin Docker). El resto corre sobre H2.

---

## Desplegar

| Opción | Costo | Guía |
|---|---|---|
| **Nube gratis** (Supabase + Render + Vercel) — la actual | $0 | [DESPLIEGUE-NUBE.md](DESPLIEGUE-NUBE.md) |
| **Servidor propio** (VPS con Docker, MySQL, dominio y HTTPS) | VPS + dominio | [DESPLIEGUE.md](DESPLIEGUE.md) |

### Variables de entorno

| Variable | Descripción |
|---|---|
| `APP_ENV` | `development`, `demo` (permite datos de ejemplo) o `production` |
| `PUBLIC_URL`, `CORS_ORIGINS` | Dirección pública del sitio (enlaces de correos, certificados) |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Conexión JDBC a MySQL o PostgreSQL (`DB_POOL_SIZE` opcional) |
| `JPA_DDL_AUTO` | `validate` (MySQL) o `none` (PostgreSQL) |
| `JWT_SECRET` | 32+ caracteres aleatorios |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Administrador inicial (solo con la base vacía) |
| `DEMO_DATA` | `true` carga datos de ejemplo |
| `GOOGLE_CLIENT_ID` | Botón "Iniciar sesión con Google" (opcional) |
| `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | Gmail y su contraseña de aplicación (SMTP directo) |
| `MAIL_RELAY_URL`, `MAIL_RELAY_SECRET` | Puente de correo por Vercel, para servidores que bloquean SMTP |
| `BREVO_API_KEY` | Alternativa al puente: correo por la API de Brevo |
| `SUPABASE_URL`, `SUPABASE_SERVICE_KEY`, `SUPABASE_BUCKET` | Archivos en Supabase Storage (vacío = en la base) |
| `FCM_CREDENTIALS` | Ruta del JSON de la cuenta de servicio de Firebase (push, opcional) |
| `COMPANY_NAME`, `COMPANY_NIT`, `COMPANY_CITY`, `COMPANY_ADDRESS` | Datos en certificados, PDF, correos y XML DIAN |
| `DIAN_PREFIJO`, `DIAN_AMBIENTE`, `DIAN_SOFTWARE_ID`, `DIAN_SOFTWARE_PIN`, `DIAN_DEPARTAMENTO`, `DIAN_MUNICIPIO` | Datos del XML de nómina electrónica |

Orden del correo: si existe `MAIL_RELAY_URL` usa el puente de Vercel; si no, `BREVO_API_KEY`; si no, SMTP.

### Correos que envía

- **Cuenta:** activación con contraseña temporal, recuperación de contraseña, contraseña cambiada y
  contraseña restablecida por el administrador.
- **Mensajes:** "tiene un mensaje nuevo" (solo con el primer mensaje sin leer de cada persona, sin el texto).
- **Nómina y pagos:** nómina lista para aprobar, desprendible disponible, pago consignado.
- **Novedades:** incapacidad o vacaciones por revisar y su respuesta al trabajador.
- **SG-SST:** accidente reportado, equipo NO APTO en inspección, exámenes médicos vencidos (lunes).
- **Almacén:** resumen diario de stock bajo y mantenimientos.

Se prueban en *Administración > Correo*. Los avisos de negocio se apagan con el parámetro `NOTIFICACIONES_CORREO = 0`.

---

## App móvil (APK)

```powershell
cd mobile
flutter build apk --release --dart-define=API_URL=https://automine-ten.vercel.app
```

El APK queda en `mobile/build/app/outputs/flutter-apk/app-release.apk`. Funciones y opciones en
[mobile/README.md](mobile/README.md).

---

## Estructura

```
automine-platform/
  backend/            API Spring Boot. Paquetes por módulo: security, empleados, nomina, dian, consignaciones,
                      certificados, incapacidades, prestaciones, asistencia, inventario, produccion, sgsst,
                      salud, inspecciones, contabilidad, reportes, chat, notificaciones, push, common
    src/main/resources/db/migration/mysql        Migraciones Flyway para MySQL (V1-V11)
    src/main/resources/db/migration/postgresql   Las mismas migraciones para PostgreSQL/Supabase
  web/                Plataforma web React (vercel.json y api/enviar-correo.js para Vercel)
  mobile/             App Flutter
  scripts/            Arranque, despliegue y parada en local (PowerShell)
  deploy/             Instalador y respaldos para servidor propio
  docs/API.md         Referencia de la API
  Dockerfile          Imagen única API + web
  docker-compose.yml  Servidor propio con MySQL, HTTPS (Caddy) y respaldos
  render.yaml         Blueprint para Render (nube gratis)
```

Los parámetros legales están en **Administración > Parámetros** (valores generales y, abajo, los valores por
fecha de vigencia). Revise que correspondan al año vigente.
