import express from 'express';
import helmet from 'helmet';
import cors from 'cors';
import rateLimit from 'express-rate-limit';
import authRoutes      from './modules/auth/auth.routes';
import tasksRoutes     from './modules/tasks/tasks.routes';
import categoriesRoutes from './modules/categories/categories.routes';
import remindersRoutes  from './modules/reminders/reminders.routes';
import { errorMiddleware } from './middleware/error.middleware';

const app = express();

app.use(helmet());
app.use(cors());
app.use(express.json());
app.use(rateLimit({ windowMs: 15 * 60 * 1000, max: 1000, standardHeaders: true, legacyHeaders: false }));

app.get('/api/health', (_req, res) => res.json({ success: true, message: 'OK' }));

app.use('/api/auth',       authRoutes);
app.use('/api/tasks',      tasksRoutes);
app.use('/api/categories', categoriesRoutes);
app.use('/api/reminders',  remindersRoutes);

app.use(errorMiddleware as express.ErrorRequestHandler);

export default app;
