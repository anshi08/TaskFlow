import { Request, Response, NextFunction } from 'express';
import * as service from './categories.service';

export async function getCategories(req: Request, res: Response, next: NextFunction) {
  try { res.json({ success: true, data: await service.getCategories(req.user!.userId) }); }
  catch (err) { next(err); }
}
export async function createCategory(req: Request, res: Response, next: NextFunction) {
  try { res.status(201).json({ success: true, data: await service.createCategory(req.user!.userId, req.body) }); }
  catch (err) { next(err); }
}
export async function updateCategory(req: Request, res: Response, next: NextFunction) {
  try { res.json({ success: true, data: await service.updateCategory(req.params.id, req.user!.userId, req.body) }); }
  catch (err) { next(err); }
}
export async function deleteCategory(req: Request, res: Response, next: NextFunction) {
  try { await service.deleteCategory(req.params.id, req.user!.userId); res.json({ success: true, message: 'Category deleted' }); }
  catch (err) { next(err); }
}
