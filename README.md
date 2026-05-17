# App de Reportes Geolocalizados

Proyecto integrador con dos partes que se comunican por una API REST:

- **`backend/`** — API en Node.js + Express + Prisma (SQLite) con autenticación
  JWT y subida de imágenes.
- **`android/`** — App Android nativa en Kotlin + Jetpack Compose que registra
  usuarios, captura reportes con foto (cámara nativa) y ubicación GPS, los envía
  al backend y los consulta en una lista con detalle.

## Requisitos previos

- **Node.js 20 o superior** (incluye npm).
- **Android Studio Ladybug o superior**, con un SDK de Android 35 instalado.
- Un **dispositivo Android físico** (Android 8.0 / API 26+) con la **depuración
  por USB** activada, o un emulador.

---

## 1. Ejecutar el backend

```bash
cd backend
cp .env.example .env
npm install
npm run prisma:migrate   # crea dev.db y genera el cliente Prisma
npm run dev              # arranca en http://localhost:8080
```

El servidor queda escuchando en `http://localhost:8080`. Déjalo corriendo
mientras usas la app.

### Credenciales de prueba

Puedes registrar un usuario desde la propia app, o crear uno con curl:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@demo.com","password":"123456","name":"Demo"}'
```

Sugeridas para probar: **demo@demo.com** / **123456**.

---

## 2. Ejecutar la app Android

1. Abre la carpeta **`android/`** en Android Studio y espera a que termine la
   sincronización de Gradle.
2. Conecta el dispositivo por USB con la **depuración USB** activada (o inicia
   un emulador).
3. **Importante — ejecuta este comando en una terminal antes de probar:**

   ```bash
   adb reverse tcp:8080 tcp:8080
   ```

   La app usa como URL base `http://localhost:8080/`. En un teléfono,
   `localhost` es el propio teléfono, no tu PC. `adb reverse` redirige el
   puerto 8080 del teléfono al puerto 8080 del PC, de modo que la app pueda
   alcanzar el backend que corre en tu computadora. (En el emulador también
   funciona; alternativamente el emulador puede usar `10.0.2.2`.)

4. Pulsa **Run** en Android Studio.

> Si reinicias el dispositivo o el servidor ADB, vuelve a ejecutar
> `adb reverse tcp:8080 tcp:8080`.

---

## Flujo de la app

1. **Splash** — comprueba si hay sesión válida.
2. **Registro / Login** — crea una cuenta o inicia sesión (se guarda el JWT).
3. **Lista de reportes** — tarjetas con foto, título, fecha y coordenadas;
   pull-to-refresh y botón **+** para crear.
4. **Crear reporte** — título, descripción, ubicación GPS y foto tomada con la
   cámara nativa; se envía como `multipart/form-data`.
5. **Detalle** — imagen grande, descripción completa, fecha y coordenadas.

## Estructura del proyecto

```
.
├── backend/    API Node.js + Express + Prisma (ver backend/README.md)
├── android/    Proyecto de Android Studio (Kotlin + Compose)
└── README.md   este archivo
```

## Notas técnicas

- El backend permite CORS de cualquier origen (entorno de desarrollo).
- La app permite tráfico HTTP en texto plano solo hacia `localhost`,
  `127.0.0.1` y `10.0.2.2` (ver `network_security_config.xml`).
- El JWT expira a los 7 días; al expirar, la app cierra sesión automáticamente.
- Las imágenes subidas se guardan en `backend/uploads/` y se sirven en
  `http://localhost:8080/uploads/<archivo>`.
