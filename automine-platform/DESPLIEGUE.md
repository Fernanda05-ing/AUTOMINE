# Guía de despliegue de AUTOMINE

Resultado final: AUTOMINE en **https://su-dominio** con certificado HTTPS automático, base de datos MySQL,
correos desde Gmail y una copia de seguridad diaria. Todo corre en un solo servidor con Docker.

Tiempo estimado: 1 hora, la mayor parte esperando que el dominio se active.

> ¿Sin presupuesto para un servidor? La opción gratuita (Supabase + Render + Vercel), que es la que está
> publicada hoy, se explica en [DESPLIEGUE-NUBE.md](DESPLIEGUE-NUBE.md). En un servidor propio el correo
> sale directo por Gmail: no necesita el puente de Vercel ni Brevo.

---

## Paso 1. Comprar el dominio

Compre el dominio en un registrador: para `.com.co` o `.co`, cualquier registrador acreditado
(GoDaddy, Namecheap, Hostinger, entre otros); para `.com`, cualquiera de ellos también.

Ejemplos de nombres: `automine.com.co`, `automine.co`, `automine-sas.com`.

No compre "hosting" ni "correo" adicionales: solo el dominio.

## Paso 2. Contratar el servidor (VPS)

Cree un servidor con estas características en cualquier proveedor (DigitalOcean, Hetzner, Vultr, AWS Lightsail, Contabo...):

| Opción | Valor |
|---|---|
| Sistema operativo | **Ubuntu 24.04 LTS** |
| Memoria | **2 GB** mínimo (recomendado 4 GB) |
| Disco | 25 GB o más |
| Región | La más cercana a Colombia (por ejemplo, Estados Unidos este o São Paulo) |

Al crearlo el proveedor le da una **dirección IP pública** (ejemplo `203.0.113.25`) y un usuario `root`.
Guárdelos.

## Paso 3. Apuntar el dominio al servidor (DNS)

En el panel del registrador del dominio, sección **DNS**, cree estos registros:

| Tipo | Nombre / Host | Valor | TTL |
|---|---|---|---|
| A | `@` | IP del servidor | 600 |
| A | `www` | IP del servidor | 600 |

Borre otros registros A o "parking" que el registrador haya creado para `@` o `www`.
El cambio tarda entre 5 minutos y unas horas. Para comprobarlo, en una terminal:

```bash
nslookup su-dominio.com.co
```

Cuando responda con la IP del servidor, continúe.

## Paso 4. Preparar Gmail para enviar correos

AUTOMINE envía correos (recuperación de contraseña, bienvenida, nómina, pagos, accidentes) desde una cuenta de Gmail.
Se recomienda una cuenta exclusiva, por ejemplo `notificaciones.automine@gmail.com`.

1. Entre a esa cuenta y active la **Verificación en dos pasos**: *Cuenta de Google > Seguridad > Verificación en dos pasos*.
2. Abra **https://myaccount.google.com/apppasswords**.
3. Escriba el nombre `AUTOMINE` y pulse **Crear**.
4. Google muestra una **contraseña de 16 letras**. Cópiela (sin espacios): es la que pide el instalador.
   No es la contraseña normal de la cuenta.

## Paso 4b (opcional). Iniciar sesión con Google

Permite que los usuarios entren con el botón **"Iniciar sesión con Google"**. Solo pueden entrar quienes
ya tengan usuario en AUTOMINE con ese mismo correo de Google (las cuentas las crea la empresa).

1. Abra **https://console.cloud.google.com** con una cuenta de Google y cree un proyecto llamado `AUTOMINE`.
2. Menú **APIs y servicios > Pantalla de consentimiento de OAuth** (o *Google Auth Platform > Branding*):
   - Tipo de usuario: **Externo**.
   - Nombre de la app: `AUTOMINE`; correo de asistencia: el suyo; logo opcional.
   - Público (*Audience*): pulse **Publicar app** para que cualquier cuenta de Google pueda usar el botón
     (mientras esté en "Prueba", solo entran las cuentas que agregue como usuarios de prueba).
3. Menú **APIs y servicios > Credenciales > Crear credenciales > ID de cliente de OAuth**:
   - Tipo de aplicación: **Aplicación web**. Nombre: `AUTOMINE web`.
   - **Orígenes autorizados de JavaScript**: agregue `https://su-dominio`
     (y para probar en su computador: `http://localhost:8081` y `http://localhost:5173`).
   - No hace falta llenar "URI de redireccionamiento".
4. Pulse **Crear** y copie el **ID de cliente** (termina en `.apps.googleusercontent.com`).
   El instalador lo pide; también puede ponerlo después en `.env` como `GOOGLE_CLIENT_ID=...` y ejecutar
   `docker compose up -d`.

El ID de cliente no es secreto (aparece en la página de inicio de sesión). El "secreto del cliente" que
también muestra Google **no** se necesita.

## Paso 5. Instalar AUTOMINE en el servidor

Conéctese al servidor (en Windows sirve PowerShell):

```bash
ssh root@IP-DEL-SERVIDOR
```

Descargue el código y ejecute el instalador:

```bash
git clone https://github.com/Fernanda05-ing/AUTOMINE.git
cd AUTOMINE/automine-platform
sudo sh deploy/instalar.sh
```

Si el repositorio es privado, GitHub pedirá usuario y un *token* personal
(GitHub > Settings > Developer settings > Personal access tokens) en lugar de la contraseña.

El instalador pregunta:

- **Dominio**: el del paso 1 (sin `https://`). Para incluir `www`, escriba `su-dominio.com.co, www.su-dominio.com.co`.
- **Correo del administrador**: con el que va a ingresar.
- **Cuenta y contraseña de aplicación de Gmail**: las del paso 4 (puede dejarlas vacías y configurarlas después).
- **Nombre y NIT de la empresa**: aparecen en certificados, desprendibles y correos.
- **Datos de demostración**: responda `s` solo si es para una presentación. En la operación real responda `N`.

Al final muestra la **contraseña temporal del administrador**: anótela.
La primera construcción tarda de 5 a 10 minutos.

## Paso 6. Verificar

1. Abra **https://su-dominio** (el candado de HTTPS aparece solo; si tarda, espere 1 o 2 minutos).
2. Ingrese con el correo del administrador y la contraseña temporal; el sistema le pedirá crear la suya.
3. Vaya a **Administración > Correo** y envíe un **correo de prueba** a su correo personal.
4. Vaya a **Administración > Parámetros** y revise los **valores por fecha de vigencia** (salario mínimo y
   auxilio 2025 y 2026, divisor de horas por la jornada de 42 h, recargo dominical de la Ley 2466). Agregue
   los del año siguiente cuando salga el decreto.
5. Cree los usuarios reales en **Administración > Usuarios** o al registrar empleados (casilla *Crear usuario*).
   Cada persona recibe un correo con su contraseña temporal.

## Paso 6b (opcional). Notificaciones push y nómina electrónica

- **Push:** cree un proyecto en Firebase, descargue el JSON de una cuenta de servicio en el servidor y ponga
  su ruta en `.env` como `FCM_CREDENTIALS=/ruta/al/archivo.json`. La app se compila con
  `--dart-define=FCM_API_KEY=... FCM_APP_ID=... FCM_SENDER_ID=... FCM_PROJECT_ID=...`. Sin esto, todo funciona sin push.
- **XML DIAN:** complete en `.env` `COMPANY_ADDRESS`, `DIAN_DEPARTAMENTO` y `DIAN_MUNICIPIO` (códigos DANE).
  `DIAN_SOFTWARE_ID` y `DIAN_SOFTWARE_PIN` se obtienen al habilitar el software ante la DIAN.

## Paso 7. App móvil apuntando al servidor

En el computador de desarrollo:

```powershell
cd automine-platform\mobile
flutter build apk --release --dart-define=API_URL=https://su-dominio
```

El APK queda en `mobile\build\app\outputs\flutter-apk\app-release.apk` y se puede compartir a los trabajadores.

---

## Operación diaria

Todos los comandos se ejecutan en el servidor, dentro de `AUTOMINE/automine-platform`.

| Tarea | Comando |
|---|---|
| Ver el estado | `docker compose ps` |
| Ver registros de la aplicación | `docker compose logs -f app` |
| Actualizar a una nueva versión | `git pull && docker compose up -d --build` |
| Reiniciar | `docker compose restart app` |
| Ver respaldos | `ls -lh respaldos/` |
| Restaurar un respaldo | `sh deploy/restaurar.sh respaldos/automine_AAAAMMDD_HHMMSS.sql.gz` |
| Cambiar correo, NIT, etc. | Editar `.env` y luego `docker compose up -d` |

**Respaldos:** se crea uno cada día en la carpeta `respaldos/` y se conservan 14 días
(`BACKUP_RETENTION_DAYS` en `.env`). Se recomienda copiar esa carpeta periódicamente fuera del servidor
(por ejemplo, a Google Drive o activando los *snapshots* del proveedor del VPS).

## Problemas frecuentes

| Síntoma | Causa y solución |
|---|---|
| El navegador dice que el sitio no es seguro | El DNS aún no apunta al servidor o se abrió antes de tiempo. Verifique el paso 3 y ejecute `docker compose restart caddy`. |
| No llegan los correos | Revise en *Administración > Correo*. Si dice "no configurado", complete `MAIL_USERNAME` y `MAIL_PASSWORD` en `.env`. Si el proveedor bloquea el puerto 587, agregue `MAIL_PORT=465`, `MAIL_SSL=true` y `MAIL_STARTTLS=false`. Revise también la carpeta de spam. |
| La aplicación no arranca | `docker compose logs app`. Si menciona `JWT_SECRET`, la clave en `.env` es la de ejemplo: cámbiela. |
| Se acaba la memoria al construir | Use un servidor de 4 GB o agregue memoria de intercambio: `fallocate -l 2G /swapfile && chmod 600 /swapfile && mkswap /swapfile && swapon /swapfile`. |
