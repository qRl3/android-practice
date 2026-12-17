"""REST-бекенд бібліотеки: Flask + MySQL.
Автентифікація: POST /api/login повертає токен, далі заголовок Authorization: Bearer <token>.
Авторизація: читати можуть усі ролі, змінювати книги й авторів — editor і admin."""
import os
import secrets
from functools import wraps

import pymysql
from flask import Flask, g, jsonify, request
from werkzeug.security import check_password_hash, generate_password_hash

app = Flask(__name__)
app.json.ensure_ascii = False

DB = dict(host=os.getenv("DB_HOST", "127.0.0.1"), port=int(os.getenv("DB_PORT", "3306")),
          user=os.getenv("DB_USER", "library"), password=os.getenv("DB_PASSWORD", "library"),
          database=os.getenv("DB_NAME", "library"), charset="utf8mb4",
          cursorclass=pymysql.cursors.DictCursor, autocommit=True)


def db():
    if "db" not in g:
        g.db = pymysql.connect(**DB)
    return g.db


@app.teardown_appcontext
def close_db(_):
    conn = g.pop("db", None)
    if conn:
        conn.close()


def query(sql, args=(), one=False):
    with db().cursor() as cur:
        cur.execute(sql, args)
        rows = cur.fetchall()
    return (rows[0] if rows else None) if one else rows


def execute(sql, args=()):
    with db().cursor() as cur:
        cur.execute(sql, args)
        return cur.lastrowid


def error(message, code):
    return jsonify({"error": message}), code


def auth_required(*roles):
    """Перевіряє токен і, якщо передано ролі, чи має користувач одну з них."""
    def decorator(fn):
        @wraps(fn)
        def wrapper(*args, **kwargs):
            header = request.headers.get("Authorization", "")
            token = header[7:] if header.startswith("Bearer ") else ""
            user = query("SELECT u.id, u.login, u.role FROM tokens t JOIN users u ON u.id = t.user_id "
                         "WHERE t.token = %s", (token,), one=True)
            if not user:
                return error("Потрібна автентифікація", 401)
            if roles and user["role"] not in roles:
                return error(f"Недостатньо прав: роль {user['role']}", 403)
            g.user = user
            return fn(*args, **kwargs)
        return wrapper
    return decorator


@app.post("/api/login")
def login():
    data = request.get_json(force=True)
    user = query("SELECT * FROM users WHERE login = %s", (data.get("login", ""),), one=True)
    if not user or not check_password_hash(user["password_hash"], data.get("password", "")):
        return error("Невірний логін або пароль", 401)
    token = secrets.token_hex(32)
    execute("INSERT INTO tokens (token, user_id) VALUES (%s, %s)", (token, user["id"]))
    return jsonify({"token": token, "login": user["login"], "role": user["role"]})


@app.post("/api/logout")
@auth_required()
def logout():
    token = request.headers["Authorization"][7:]
    execute("DELETE FROM tokens WHERE token = %s", (token,))
    return jsonify({"ok": True})


# ---------------- Автори ----------------
@app.get("/api/authors")
@auth_required()
def list_authors():
    return jsonify(query("SELECT a.id, a.full_name, COUNT(b.id) AS books FROM authors a "
                         "LEFT JOIN books b ON b.author_id = a.id GROUP BY a.id ORDER BY a.full_name"))


@app.post("/api/authors")
@auth_required("editor", "admin")
def add_author():
    name = (request.get_json(force=True).get("full_name") or "").strip()
    if not name:
        return error("Ім'я автора обов'язкове", 400)
    try:
        new_id = execute("INSERT INTO authors (full_name) VALUES (%s)", (name,))
    except pymysql.err.IntegrityError:
        return error("Такий автор уже є", 409)
    return jsonify({"id": new_id, "full_name": name}), 201


@app.put("/api/authors/<int:author_id>")
@auth_required("editor", "admin")
def update_author(author_id):
    name = (request.get_json(force=True).get("full_name") or "").strip()
    if not name:
        return error("Ім'я автора обов'язкове", 400)
    execute("UPDATE authors SET full_name = %s WHERE id = %s", (name, author_id))
    return jsonify({"id": author_id, "full_name": name})


@app.delete("/api/authors/<int:author_id>")
@auth_required("editor", "admin")
def delete_author(author_id):
    try:
        execute("DELETE FROM authors WHERE id = %s", (author_id,))
    except pymysql.err.IntegrityError:
        return error("Не можна видалити автора, у якого є книги", 409)
    return jsonify({"ok": True})


# ---------------- Книги ----------------
@app.get("/api/books")
@auth_required()
def list_books():
    return jsonify(query("SELECT b.id, b.title, b.year, b.author_id, a.full_name AS author FROM books b "
                         "JOIN authors a ON a.id = b.author_id ORDER BY b.title"))


def book_payload():
    data = request.get_json(force=True)
    title = (data.get("title") or "").strip()
    try:
        year, author_id = int(data.get("year")), int(data.get("author_id"))
    except (TypeError, ValueError):
        return None
    if not title or year < 1450 or year > 2100:
        return None
    return title, year, author_id


@app.post("/api/books")
@auth_required("editor", "admin")
def add_book():
    p = book_payload()
    if not p:
        return error("Некоректні дані книги", 400)
    new_id = execute("INSERT INTO books (title, year, author_id) VALUES (%s, %s, %s)", p)
    return jsonify({"id": new_id}), 201


@app.put("/api/books/<int:book_id>")
@auth_required("editor", "admin")
def update_book(book_id):
    p = book_payload()
    if not p:
        return error("Некоректні дані книги", 400)
    execute("UPDATE books SET title = %s, year = %s, author_id = %s WHERE id = %s", (*p, book_id))
    return jsonify({"id": book_id})


@app.delete("/api/books/<int:book_id>")
@auth_required("editor", "admin")
def delete_book(book_id):
    execute("DELETE FROM books WHERE id = %s", (book_id,))
    return jsonify({"ok": True})


def seed():
    """Створює таблиці й початкові дані, якщо база порожня."""
    conn = pymysql.connect(**DB)
    with conn.cursor() as cur:
        for stmt in open(os.path.join(os.path.dirname(__file__), "schema.sql"), encoding="utf-8").read().split(";"):
            if stmt.strip():
                cur.execute(stmt)
        cur.execute("SELECT COUNT(*) AS n FROM users")
        if cur.fetchone()["n"] == 0:
            for login_, pwd, role in [("admin", "admin123", "admin"), ("editor", "editor123", "editor"),
                                      ("reader", "reader123", "reader")]:
                cur.execute("INSERT INTO users (login, password_hash, role) VALUES (%s, %s, %s)",
                            (login_, generate_password_hash(pwd), role))
            authors = ["Іван Франко", "Михайло Коцюбинський", "Валер'ян Підмогильний", "Леся Українка"]
            for a in authors:
                cur.execute("INSERT INTO authors (full_name) VALUES (%s)", (a,))
            books = [("Захар Беркут", 1883, 1), ("Перехресні стежки", 1900, 1),
                     ("Тіні забутих предків", 1911, 2), ("Місто", 1928, 3), ("Лісова пісня", 1911, 4)]
            cur.executemany("INSERT INTO books (title, year, author_id) VALUES (%s, %s, %s)", books)
    conn.close()


if __name__ == "__main__":
    seed()
    app.run(host="0.0.0.0", port=int(os.getenv("PORT", "5000")))
