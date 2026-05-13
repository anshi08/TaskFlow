import { Request, Response, NextFunction } from 'express';
import * as tasksService from './tasks.service';

export async function getTasks(req: Request, res: Response, next: NextFunction) {
  try {
    const result = await tasksService.getTasks(req.user!.userId, req.query as Record<string, string>);
    res.json({ success: true, ...result });
  } catch (err) { next(err); }
}

export async function getToday(req: Request, res: Response, next: NextFunction) {
  try {
    const data = await tasksService.getTodayTasks(req.user!.userId);
    res.json({ success: true, data });
  } catch (err) { next(err); }
}

export async function getOverdue(req: Request, res: Response, next: NextFunction) {
  try {
    const data = await tasksService.getOverdueTasks(req.user!.userId);
    res.json({ success: true, data });
  } catch (err) { next(err); }
}

export async function getTask(req: Request, res: Response, next: NextFunction) {
  try {
    const data = await tasksService.getTaskById(req.params.id, req.user!.userId);
    res.json({ success: true, data });
  } catch (err) { next(err); }
}

export async function createTask(req: Request, res: Response, next: NextFunction) {
  try {
    const data = await tasksService.createTask(req.user!.userId, req.body);
    res.status(201).json({ success: true, data });
  } catch (err) { next(err); }
}

export async function updateTask(req: Request, res: Response, next: NextFunction) {
  try {
    const data = await tasksService.updateTask(req.params.id, req.user!.userId, req.body);
    res.json({ success: true, data });
  } catch (err) { next(err); }
}

export async function patchStatus(req: Request, res: Response, next: NextFunction) {
  try {
    const data = await tasksService.patchStatus(req.params.id, req.user!.userId, req.body.status);
    res.json({ success: true, data });
  } catch (err) { next(err); }
}

export async function deleteTask(req: Request, res: Response, next: NextFunction) {
  try {
    await tasksService.deleteTask(req.params.id, req.user!.userId);
    res.json({ success: true, message: 'Task deleted' });
  } catch (err) { next(err); }
}
