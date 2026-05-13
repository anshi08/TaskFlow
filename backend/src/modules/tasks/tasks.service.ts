import { Prisma } from '@prisma/client';
import { prisma } from '../../config/prisma';
import { NotFoundError } from '../../types';

const taskInclude = { category: true, reminders: { orderBy: { remindAt: 'asc' as const } } };

export async function getTasks(userId: string, query: Record<string, string>) {
  const { status, priority, categoryId, search, sort = 'createdAt', order = 'desc', page = '1', limit = '20' } = query;

  const where: Prisma.TaskWhereInput = { userId };
  if (status)     where.status     = status as any;
  if (priority)   where.priority   = priority as any;
  if (categoryId) where.categoryId = categoryId;
  if (search)     where.title      = { contains: search };

  const skip  = (parseInt(page) - 1) * parseInt(limit);
  const take  = parseInt(limit);
  const orderBy: Prisma.TaskOrderByWithRelationInput = { [sort]: order };

  const [tasks, total] = await Promise.all([
    prisma.task.findMany({ where, include: taskInclude, orderBy, skip, take }),
    prisma.task.count({ where }),
  ]);

  return { data: tasks, meta: { total, page: parseInt(page), limit: take } };
}

export async function getTaskById(id: string, userId: string) {
  const task = await prisma.task.findFirst({ where: { id, userId }, include: taskInclude });
  if (!task) throw new NotFoundError('Task not found');
  return task;
}

export async function getTodayTasks(userId: string) {
  const start = new Date(); start.setHours(0, 0, 0, 0);
  const end   = new Date(); end.setHours(23, 59, 59, 999);
  return prisma.task.findMany({
    where: { userId, dueDate: { gte: start, lte: end } },
    include: taskInclude,
    orderBy: { dueDate: 'asc' },
  });
}

export async function getOverdueTasks(userId: string) {
  return prisma.task.findMany({
    where: { userId, dueDate: { lt: new Date() }, status: { not: 'COMPLETED' } },
    include: taskInclude,
    orderBy: { dueDate: 'asc' },
  });
}

export async function createTask(userId: string, data: any) {
  return prisma.task.create({
    data: {
      userId,
      title:       data.title,
      description: data.description,
      priority:    data.priority,
      categoryId:  data.categoryId,
      dueDate:     data.dueDate ? new Date(data.dueDate) : undefined,
    },
    include: taskInclude,
  });
}

export async function updateTask(id: string, userId: string, data: any) {
  await getTaskById(id, userId);
  return prisma.task.update({
    where: { id },
    data: {
      title:       data.title,
      description: data.description,
      priority:    data.priority,
      categoryId:  data.categoryId,
      dueDate:     data.dueDate ? new Date(data.dueDate) : undefined,
    },
    include: taskInclude,
  });
}

export async function patchStatus(id: string, userId: string, status: string) {
  await getTaskById(id, userId);
  return prisma.task.update({
    where: { id },
    data: {
      status: status as any,
      completedAt: status === 'COMPLETED' ? new Date() : null,
    },
    include: taskInclude,
  });
}

export async function deleteTask(id: string, userId: string) {
  await getTaskById(id, userId);
  await prisma.task.delete({ where: { id } });
}
