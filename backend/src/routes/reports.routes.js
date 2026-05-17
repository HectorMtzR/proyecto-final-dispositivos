// Rutas de reportes (todas requieren autenticación).
import { Router } from 'express';
import { listReports, getReport, createReport } from '../controllers/reports.controller.js';
import { requireAuth } from '../middleware/auth.js';
import { upload } from '../middleware/upload.js';

const router = Router();

router.get('/', requireAuth, listReports);
router.get('/:id', requireAuth, getReport);
router.post('/', requireAuth, upload.single('image'), createReport);

export default router;
