const assert = require('node:assert/strict');
const { spawn } = require('node:child_process');
const { once } = require('node:events');
const { mkdtempSync, rmSync } = require('node:fs');
const { join, resolve } = require('node:path');
const { tmpdir } = require('node:os');
const { test } = require('node:test');
const Database = require('better-sqlite3');

async function launch(t, databaseFile) {
  const child = spawn(process.execPath, [resolve(__dirname, '../src/server.js')], {
    env: { ...process.env, TODO_DB_PATH: databaseFile },
    stdio: ['ignore', 'pipe', 'pipe'],
  });
  const closed = once(child, 'close');
  t.after(async () => {
    if (child.exitCode === null && child.signalCode === null) child.kill();
    await closed;
  });
  await new Promise((resolveReady, reject) => {
    let output = '';
    let errors = '';
    child.stderr.setEncoding('utf8').on('data', chunk => { errors += chunk; });
    child.stdout.setEncoding('utf8').on('data', chunk => {
      output += chunk;
      if (output.includes('3000')) resolveReady();
    });
    child.once('error', reject);
    closed.then(([code]) => reject(new Error(`Server exited (${code}): ${errors}`)), reject);
  });
  return async (path, method = 'GET', body) => fetch(`http://127.0.0.1:3000${path}`, {
    method,
    ...(body === undefined ? {} : { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) }),
  });
}

test('startup on port 3000 creates the tasks table with enforced defaults', { timeout: 10000 }, async t => {
  const dir = mkdtempSync(join(process.env.TMPDIR || tmpdir(), 'todo-test-'));
  const file = join(dir, 'todo.sqlite');
  await launch(t, file);
  t.after(() => rmSync(dir, { recursive: true, force: true }));
  const db = new Database(file, { fileMustExist: true });
  try {
    const insert = db.prepare('INSERT INTO tasks (title) VALUES (?)');
    const first = insert.run('Первая').lastInsertRowid;
    assert.deepEqual(db.prepare('SELECT * FROM tasks').get(), { id: first, title: 'Первая', done: 0 });
    assert.throws(() => db.prepare('INSERT INTO tasks (title, done) VALUES (?, ?)').run('Неверная', 2), { code: 'SQLITE_CONSTRAINT_CHECK' });
    db.prepare('DELETE FROM tasks WHERE id = ?').run(first);
    assert.ok(insert.run('Вторая').lastInsertRowid > first);
  } finally {
    db.close();
  }
});

test('task API lists, creates, updates and deletes tasks', { timeout: 10000 }, async t => {
  const dir = mkdtempSync(join(process.env.TMPDIR || tmpdir(), 'todo-test-'));
  const request = await launch(t, join(dir, 'todo.sqlite'));
  t.after(() => rmSync(dir, { recursive: true, force: true }));

  const empty = await request('/tasks');
  assert.equal(empty.status, 200);
  assert.deepEqual(await empty.json(), []);

  const created = await request('/tasks', 'POST', { title: 'Купить хлеб' });
  assert.equal(created.status, 201);
  const task = await created.json();
  assert.deepEqual(task, { id: 1, title: 'Купить хлеб', done: 0 });
  assert.deepEqual(await (await request('/tasks')).json(), [task]);

  const updated = await request('/tasks/1', 'PATCH', { done: 1 });
  assert.equal(updated.status, 200);
  assert.deepEqual(await updated.json(), { ...task, done: 1 });
  const reopened = await request('/tasks/1', 'PATCH', { done: 0 });
  assert.equal(reopened.status, 200);
  assert.deepEqual(await reopened.json(), task);

  for (const response of [
    await request('/tasks', 'POST', { title: ' ' }),
    await request('/tasks', 'POST', null),
    await request('/tasks/1', 'PATCH', { done: 2 }),
    await request('/tasks/abc', 'DELETE'),
  ]) {
    assert.equal(response.status, 400);
    assert.equal(typeof (await response.json()).error, 'string');
  }
  const invalidJson = await fetch('http://127.0.0.1:3000/tasks', {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: '{',
  });
  assert.equal(invalidJson.status, 400);
  assert.equal(typeof (await invalidJson.json()).error, 'string');

  const deleted = await request('/tasks/1', 'DELETE');
  assert.equal(deleted.status, 204);
  assert.equal(await deleted.text(), '');
  assert.deepEqual(await (await request('/tasks')).json(), []);
  for (const response of [
    await request('/tasks/1', 'PATCH', { done: 1 }),
    await request('/tasks/1', 'DELETE'),
  ]) {
    assert.equal(response.status, 404);
    assert.equal(typeof (await response.json()).error, 'string');
  }
});
