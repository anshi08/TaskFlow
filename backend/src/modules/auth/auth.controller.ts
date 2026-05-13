import { Request, Response, NextFunction } from 'express';
import * as authService from './auth.service';

export async function register(req: Request, res: Response, next: NextFunction) {
  try {
    const result = await authService.register(req.body.fullName, req.body.email, req.body.password);
    res.status(201).json({ success: true, data: result });
  } catch (err) { next(err); }
}

export async function login(req: Request, res: Response, next: NextFunction) {
  try {
    const result = await authService.login(req.body.email, req.body.password);
    res.json({ success: true, data: result });
  } catch (err) { next(err); }
}

export async function refresh(req: Request, res: Response, next: NextFunction) {
  try {
    const result = await authService.refresh(req.body.refreshToken);
    res.json({ success: true, data: result });
  } catch (err) { next(err); }
}

export async function logout(req: Request, res: Response, next: NextFunction) {
  try {
    await authService.logout(req.body.refreshToken);
    res.json({ success: true, message: 'Logged out' });
  } catch (err) { next(err); }
}

export async function updateFcmToken(req: Request, res: Response, next: NextFunction) {
  try {
    await authService.updateFcmToken(req.user!.userId, req.body.fcmToken);
    res.json({ success: true, message: 'FCM token updated' });
  } catch (err) { next(err); }
}
