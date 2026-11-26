const express = require('express');
const openDatabase = require('./db');
const tasksRouter = require('./routes/tasks');

const db = openDatabase(process.env.TODO_DB_PATH);
const app = express();
app.use(express.json());
app.use('/tasks', tasksRouter(db));
app.use((req, res) => res.status(404).json({ error: 'Маршрут не найден' }));
app.use((err, req, res, next) => {
  if (res.headersSent) return next(err);
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ error: 'Некорректный JSON' });
  }
  if (err.status >= 400 && err.status < 500) {
    return res.status(err.status).json({ error: 'Не удалось обработать тело запроса' });
  }
  console.error(err);
  return res.status(500).json({ error: 'Внутренняя ошибка сервера' });
});

const port = 3000;
app.listen(port, '127.0.0.1', () => {
  console.log(`http://127.0.0.1:${port}`);
});
