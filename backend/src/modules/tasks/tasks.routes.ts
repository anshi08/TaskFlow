import { Router } from 'express';
import { authMiddleware } from '../../middleware/auth.middleware';
import { validate } from '../../middleware/validate.middleware';
import * as controller from './tasks.controller';
import { createTaskSchema, updateTaskSchema, patchStatusSchema } from './tasks.schema';

const router = Router();
router.use(authMiddleware);

router.get('/',          controller.getTasks);
router.get('/today',     controller.getToday);
router.get('/overdue',   controller.getOverdue);
router.get('/:id',       controller.getTask);
router.post('/',         validate(createTaskSchema), controller.createTask);
router.put('/:id',       validate(updateTaskSchema), controller.updateTask);
router.patch('/:id/status', validate(patchStatusSchema), controller.patchStatus);
router.delete('/:id',    controller.deleteTask);

export default router;
