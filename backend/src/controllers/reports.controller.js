// Controladores de reportes: listar, ver detalle y crear con imagen + GPS.
import { prisma } from '../lib/prisma.js';

/** Construye la URL absoluta de la imagen a partir del request y la ruta guardada. */
function withImageUrl(req, report) {
  const filename = report.imagePath.split('/').pop();
  return {
    ...report,
    imageUrl: `${req.protocol}://${req.get('host')}/uploads/${filename}`,
  };
}

// GET /api/reports — todos los reportes, más recientes primero.
export async function listReports(req, res, next) {
  try {
    const reports = await prisma.report.findMany({
      orderBy: { createdAt: 'desc' },
    });
    return res.status(200).json(reports.map((r) => withImageUrl(req, r)));
  } catch (err) {
    next(err);
  }
}

// GET /api/reports/:id — detalle de un reporte.
export async function getReport(req, res, next) {
  try {
    const id = Number(req.params.id);
    if (!Number.isInteger(id)) {
      return res.status(400).json({ error: 'El id debe ser numérico' });
    }

    const report = await prisma.report.findUnique({ where: { id } });
    if (!report) {
      return res.status(404).json({ error: 'Reporte no encontrado' });
    }
    return res.status(200).json(withImageUrl(req, report));
  } catch (err) {
    next(err);
  }
}

// POST /api/reports — crea un reporte (multipart/form-data con imagen).
export async function createReport(req, res, next) {
  try {
    const { title, description, latitude, longitude } = req.body || {};

    if (!title || !description || latitude === undefined || longitude === undefined) {
      return res
        .status(400)
        .json({ error: 'title, description, latitude y longitude son requeridos' });
    }
    if (!req.file) {
      return res.status(400).json({ error: 'La imagen del reporte es requerida' });
    }

    const lat = Number(latitude);
    const lng = Number(longitude);
    if (Number.isNaN(lat) || Number.isNaN(lng)) {
      return res.status(400).json({ error: 'latitude y longitude deben ser numéricos' });
    }

    const report = await prisma.report.create({
      data: {
        title,
        description,
        imagePath: `uploads/${req.file.filename}`,
        latitude: lat,
        longitude: lng,
        userId: req.user.userId,
      },
    });

    return res.status(201).json(withImageUrl(req, report));
  } catch (err) {
    next(err);
  }
}
