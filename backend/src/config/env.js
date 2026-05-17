// Carga las variables de entorno desde .env y expone la configuración tipada.
import dotenv from 'dotenv';

dotenv.config();

export const env = {
  port: Number(process.env.PORT) || 8080,
  jwtSecret: process.env.JWT_SECRET || 'cambia-este-secreto-en-produccion',
  jwtExpiresIn: '7d',
};

if (!process.env.JWT_SECRET) {
  console.warn('[config] JWT_SECRET no definido en .env — usando valor por defecto inseguro.');
}
