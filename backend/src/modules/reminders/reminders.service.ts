import { prisma } from '../../config/prisma';
import { NotFoundError } from '../../types';
import { sendPushNotification } from '../../config/firebase';

export async function getReminders(userId: string) {
  return prisma.reminder.findMany({
    where: { userId },
    include: { task: { select: { title: true } } },
    orderBy: { remindAt: 'asc' },
  });
}

export async function createReminder(userId: string, taskId: string, remindAt: string) {
  const task = await prisma.task.findFirst({ where: { id: taskId, userId } });
  if (!task) throw new NotFoundError('Task not found');
  return prisma.reminder.create({ data: { userId, taskId, remindAt: new Date(remindAt) } });
}

export async function deleteReminder(id: string, userId: string) {
  const reminder = await prisma.reminder.findFirst({ where: { id, userId } });
  if (!reminder) throw new NotFoundError('Reminder not found');
  await prisma.reminder.delete({ where: { id } });
}

export async function processReminders() {
  const due = await prisma.reminder.findMany({
    where: { remindAt: { lte: new Date() }, isSent: false },
    include: { user: true, task: { select: { title: true } } },
  });

  let sent = 0;
  for (const reminder of due) {
    if (reminder.user.fcmToken) {
      const ok = await sendPushNotification(
        reminder.user.fcmToken,
        'Task Reminder',
        reminder.task.title
      );
      if (ok) sent++;
    }
    await prisma.reminder.update({ where: { id: reminder.id }, data: { isSent: true } });
  }

  return { processed: due.length, sent };
}
