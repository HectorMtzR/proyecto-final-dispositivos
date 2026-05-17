# Backend — API de Reportes

API REST en Node.js + Express + Prisma (SQLite) con autenticación JWT y subida de
imágenes mediante `multipart/form-data`.

## Requisitos

- Node.js 20 o superior.

## Ejecución

```bash
cp .env.example .env
npm install
npm run prisma:migrate   # crea dev.db y genera el cliente Prisma
npm run dev              # arranca en http://localhost:8080
```

## Variables de entorno (`.env`)

| Variable       | Descripción                          |
|----------------|--------------------------------------|
| `PORT`         | Puerto del servidor (8080).          |
| `JWT_SECRET`   | Secreto para firmar los JWT (HS256). |
| `DATABASE_URL` | Ruta de la base SQLite.              |

## Endpoints

| Método | Ruta                  | Auth   | Descripción                          |
|--------|-----------------------|--------|--------------------------------------|
| POST   | `/api/auth/register`  | No     | Registra usuario → `{ user, token }` |
| POST   | `/api/auth/login`     | No     | Inicia sesión → `{ user, token }`    |
| GET    | `/api/auth/me`        | Bearer | Perfil del usuario autenticado       |
| GET    | `/api/reports`        | Bearer | Lista de reportes (DESC por fecha)   |
| GET    | `/api/reports/:id`    | Bearer | Detalle de un reporte                |
| POST   | `/api/reports`        | Bearer | Crea reporte (multipart con imagen)  |
| GET    | `/uploads/:filename`  | No     | Imagen estática                      |

Los errores siempre tienen la forma `{ "error": "mensaje legible" }`.

## Prueba rápida con curl

```bash
# Registro
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@demo.com","password":"123456","name":"Demo"}'

# Crear reporte (sustituye <TOKEN> y la ruta de imagen)
curl -s -X POST http://localhost:8080/api/reports \
  -H "Authorization: Bearer <TOKEN>" \
  -F "title=Bache en la calle" \
  -F "description=Bache grande frente al parque" \
  -F "latitude=19.4326" \
  -F "longitude=-99.1332" \
  -F "image=@foto.jpg"
```
