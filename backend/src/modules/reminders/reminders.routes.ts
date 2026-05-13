import { Router } from 'express';
import { authMiddleware } from '../../middleware/auth.middleware';
import * as controller from './reminders.controller';

const router = Router();

router.post('/process', controller.processReminders);  // cron — no auth
router.use(authMiddleware);
router.get('/',      controller.getReminders);
router.post('/',     controller.createReminder);
router.delete('/:id',controller.deleteReminder);

export default router;
