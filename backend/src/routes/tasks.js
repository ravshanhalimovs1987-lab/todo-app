const { Router } = require('express');

function tasksRouter(db) {
  const router = Router();
  const list = db.prepare('SELECT id, title, done FROM tasks ORDER BY id');
  const get = db.prepare('SELECT id, title, done FROM tasks WHERE id = ?');
  const insert = db.prepare('INSERT INTO tasks (title) VALUES (?)');
  const update = db.prepare('UPDATE tasks SET done = ? WHERE id = ?');
  const remove = db.prepare('DELETE FROM tasks WHERE id = ?');

  router.param('id', (req, res, next, value) => {
    const id = Number(value);
    if (!/^\d+$/.test(value) || !Number.isSafeInteger(id) || id < 1) {
      return res.status(400).json({ error: 'Некорректный ID задачи' });
    }
    req.taskId = id;
    next();
  });

  router.get('/', (req, res) => res.json(list.all()));

  router.post('/', (req, res) => {
    const title = typeof req.body?.title === 'string' ? req.body.title.trim() : '';
    if (!title) return res.status(400).json({ error: 'Укажите непустой title' });
    const { lastInsertRowid } = insert.run(title);
    return res.status(201).json(get.get(lastInsertRowid));
  });

  router.patch('/:id', (req, res) => {
    const done = req.body?.done;
    if (done !== 0 && done !== 1) {
      return res.status(400).json({ error: 'Поле done должно быть числом 0 или 1' });
    }
    if (!update.run(done, req.taskId).changes) {
      return res.status(404).json({ error: 'Задача не найдена' });
    }
    return res.json(get.get(req.taskId));
  });

  router.delete('/:id', (req, res) => {
    if (!remove.run(req.taskId).changes) {
      return res.status(404).json({ error: 'Задача не найдена' });
    }
    return res.status(204).end();
  });

  return router;
}

module.exports = tasksRouter;
