// Punto de entrada del servidor: configura Express, middlewares y rutas.
import express from 'express';
import cors from 'cors';
import morgan from 'morgan';
import { env } from './config/env.js';
import { uploadsDir } from './middleware/upload.js';
import authRoutes from './routes/auth.routes.js';
import reportsRoutes from './routes/reports.routes.js';

const app = express();

// Middlewares globales.
app.use(cors()); // desarrollo: se permiten todos los orígenes
app.use(morgan('dev'));
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Servir las imágenes subidas como archivos estáticos.
app.use('/uploads', express.static(uploadsDir));

// Health check.
app.get('/', (req, res) => {
  res.json({ status: 'ok', service: 'reportes-backend' });
});

// Rutas de la API.
app.use('/api/auth', authRoutes);
app.use('/api/reports', reportsRoutes);

// 404 para rutas no encontradas.
app.use((req, res) => {
  res.status(404).json({ error: 'Recurso no encontrado' });
});

// Manejador de errores centralizado: siempre responde { error: "..." }.
app.use((err, req, res, next) => {
  console.error('[error]', err.message);

  // Errores de multer (tamaño, tipo de archivo, etc.).
  if (err.code === 'LIMIT_FILE_SIZE') {
    return res.status(400).json({ error: 'La imagen supera el tamaño máximo (10 MB)' });
  }
  if (err.message === 'El archivo debe ser una imagen') {
    return res.status(400).json({ error: err.message });
  }

  res.status(500).json({ error: 'Error del servidor, intenta más tarde' });
});

app.listen(env.port, () => {
  console.log(`✅ Backend de reportes escuchando en http://localhost:${env.port}`);
});
