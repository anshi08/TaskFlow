import { z } from 'zod';

export const createTaskSchema = z.object({
  title:       z.string().min(1, 'Title is required'),
  description: z.string().optional(),
  priority:    z.enum(['LOW', 'MEDIUM', 'HIGH']).optional(),
  categoryId:  z.string().optional(),
  dueDate:     z.string().datetime().optional(),
});

export const updateTaskSchema = createTaskSchema.partial();

export const patchStatusSchema = z.object({
  status: z.enum(['PENDING', 'IN_PROGRESS', 'COMPLETED']),
});
