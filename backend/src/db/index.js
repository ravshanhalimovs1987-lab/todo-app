const { mkdirSync } = require('node:fs');
const { dirname, resolve } = require('node:path');
const Database = require('better-sqlite3');

function openDatabase(filename = resolve(__dirname, '../../data/todo.sqlite')) {
  mkdirSync(dirname(filename), { recursive: true });
  const db = new Database(filename);
  db.exec(`
    CREATE TABLE IF NOT EXISTS tasks (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      title TEXT NOT NULL,
      done INTEGER NOT NULL DEFAULT 0 CHECK (done IN (0, 1))
    )
  `);
  return db;
}

module.exports = openDatabase;
