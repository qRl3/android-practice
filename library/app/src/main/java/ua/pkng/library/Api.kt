package ua.pkng.library

import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/** Клієнт REST API бекенду. Мережеві запити виконуються у фоновому потоці. */
object Api {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    var token: String? = null
    var login: String = ""
    var role: String = ""

    class ApiError(val code: Int, message: String) : Exception(message)

    private fun request(method: String, path: String, body: JSONObject? = null): String {
        val conn = URL(BuildConfig.API_URL + path).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        token?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
        if (body != null) {
            conn.doOutput = true
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
        }
        val code = conn.responseCode
        val stream = if (code < 400) conn.inputStream else conn.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
        if (code >= 400) {
            val msg = runCatching { JSONObject(text).getString("error") }.getOrDefault("Помилка $code")
            throw ApiError(code, msg)
        }
        return text
    }

    /** Виконує запит у фоні, результат або помилку передає в головний потік. */
    fun <T> call(block: () -> T, onOk: (T) -> Unit, onError: (String) -> Unit) {
        executor.execute {
            try {
                val r = block()
                main.post { onOk(r) }
            } catch (e: ApiError) {
                main.post { onError(e.message ?: "Помилка") }
            } catch (e: Exception) {
                main.post { onError("Сервер недоступний: ${e.javaClass.simpleName}") }
            }
        }
    }

    fun doLogin(l: String, p: String) {
        val json = JSONObject(request("POST", "/login", JSONObject().put("login", l).put("password", p)))
        token = json.getString("token"); login = json.getString("login"); role = json.getString("role")
    }

    fun logout() { runCatching { request("POST", "/logout") }; token = null }

    fun books(): List<Book> = JSONArray(request("GET", "/books")).let { a ->
        (0 until a.length()).map { i -> a.getJSONObject(i).let {
            Book(it.getInt("id"), it.getString("title"), it.getInt("year"), it.getInt("author_id"), it.getString("author")) } }
    }

    fun authors(): List<Author> = JSONArray(request("GET", "/authors")).let { a ->
        (0 until a.length()).map { i -> a.getJSONObject(i).let {
            Author(it.getInt("id"), it.getString("full_name"), it.getInt("books")) } }
    }

    private fun bookJson(b: Book) = JSONObject().put("title", b.title).put("year", b.year).put("author_id", b.authorId)
    fun addBook(b: Book) = request("POST", "/books", bookJson(b))
    fun updateBook(b: Book) = request("PUT", "/books/${b.id}", bookJson(b))
    fun deleteBook(id: Int) = request("DELETE", "/books/$id")

    fun addAuthor(name: String) = request("POST", "/authors", JSONObject().put("full_name", name))
    fun updateAuthor(id: Int, name: String) = request("PUT", "/authors/$id", JSONObject().put("full_name", name))
    fun deleteAuthor(id: Int) = request("DELETE", "/authors/$id")
}

data class Book(val id: Int, val title: String, val year: Int, val authorId: Int, val author: String = "")

data class Author(val id: Int, val name: String, val books: Int) {
    override fun toString() = name        // так автор показується у Spinner
}
