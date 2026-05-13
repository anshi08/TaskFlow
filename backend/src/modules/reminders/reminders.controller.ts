import { Request, Response, NextFunction } from 'express';
import * as service from './reminders.service';

export async function getReminders(req: Request, res: Response, next: NextFunction) {
  try { res.json({ success: true, data: await service.getReminders(req.user!.userId) }); }
  catch (err) { next(err); }
}
export async function createReminder(req: Request, res: Response, next: NextFunction) {
  try {
    const data = await service.createReminder(req.user!.userId, req.body.taskId, req.body.remindAt);
    res.status(201).json({ success: true, data });
  } catch (err) { next(err); }
}
export async function deleteReminder(req: Request, res: Response, next: NextFunction) {
  try { await service.deleteReminder(req.params.id, req.user!.userId); res.json({ success: true, message: 'Reminder deleted' }); }
  catch (err) { next(err); }
}
export async function processReminders(_req: Request, res: Response, next: NextFunction) {
  try { res.json({ success: true, data: await service.processReminders() }); }
  catch (err) { next(err); }
}
