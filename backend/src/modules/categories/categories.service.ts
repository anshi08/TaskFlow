import { prisma } from '../../config/prisma';
import { NotFoundError } from '../../types';

export async function getCategories(userId: string) {
  const cats = await prisma.category.findMany({
    where: { userId },
    orderBy: { createdAt: 'asc' },
  });
  const counts = await prisma.task.groupBy({
    by: ['categoryId'],
    where: { userId, categoryId: { not: null } },
    _count: { _all: true },
  });
  const countMap = Object.fromEntries(counts.map(c => [c.categoryId, c._count._all]));
  return cats.map(c => ({ ...c, taskCount: countMap[c.id] ?? 0 }));
}

async function findOwned(id: string, userId: string) {
  const cat = await prisma.category.findFirst({ where: { id, userId } });
  if (!cat) throw new NotFoundError('Category not found');
  return cat;
}

export async function createCategory(userId: string, data: { name: string; colorHex?: string; icon?: string }) {
  return prisma.category.create({ data: { userId, ...data } });
}

export async function updateCategory(id: string, userId: string, data: { name?: string; colorHex?: string; icon?: string }) {
  await findOwned(id, userId);
  return prisma.category.update({ where: { id }, data });
}

export async function deleteCategory(id: string, userId: string) {
  await findOwned(id, userId);
  await prisma.category.delete({ where: { id } });
}
