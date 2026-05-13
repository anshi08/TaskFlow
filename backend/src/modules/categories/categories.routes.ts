import { Router } from 'express';
import { authMiddleware } from '../../middleware/auth.middleware';
import * as controller from './categories.controller';

const router = Router();
router.use(authMiddleware);

router.get('/',      controller.getCategories);
router.post('/',     controller.createCategory);
router.put('/:id',   controller.updateCategory);
router.delete('/:id',controller.deleteCategory);

export default router;
