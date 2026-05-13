import { Router } from 'express';
import { validate } from '../../middleware/validate.middleware';
import { authMiddleware } from '../../middleware/auth.middleware';
import * as controller from './auth.controller';
import { registerSchema, loginSchema, refreshSchema, fcmTokenSchema } from './auth.schema';

const router = Router();

router.post('/register', validate(registerSchema), controller.register);
router.post('/login',    validate(loginSchema),    controller.login);
router.post('/refresh',  validate(refreshSchema),  controller.refresh);
router.post('/logout',   validate(refreshSchema),  controller.logout);
router.put('/fcm-token', authMiddleware, validate(fcmTokenSchema), controller.updateFcmToken);

export default router;
