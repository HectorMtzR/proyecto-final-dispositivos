// Middleware de autenticación: valida el JWT del header Authorization.
import jwt from 'jsonwebtoken';
import { env } from '../config/env.js';

/**
 * Lee el header `Authorization: Bearer <token>`, verifica el JWT y agrega
 * `req.user = { userId, email }`. Responde 401 si falta o es inválido.
 */
export function requireAuth(req, res, next) {
  const header = req.headers.authorization || '';

  if (!header.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Token de autenticación requerido' });
  }

  const token = header.slice(7).trim();

  try {
    const payload = jwt.verify(token, env.jwtSecret);
    req.user = { userId: payload.userId, email: payload.email };
    next();
  } catch {
    return res.status(401).json({ error: 'Token inválido o expirado' });
  }
}
