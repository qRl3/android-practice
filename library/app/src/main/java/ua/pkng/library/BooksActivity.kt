package ua.pkng.library

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class BooksActivity : AppCompatActivity() {
    private var books: List<Book> = emptyList()
    private lateinit var list: ListView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_books)
        list = findViewById(R.id.listBooks)
        status = findViewById(R.id.textStatus)
        findViewById<TextView>(R.id.textUser).text = "Користувач: ${Api.login} (роль: ${Api.role})"

        val canEdit = Api.role != "reader"
        findViewById<Button>(R.id.btnAddBook).apply {
            visibility = if (canEdit) View.VISIBLE else View.GONE
            setOnClickListener { startActivity(Intent(this@BooksActivity, BookEditActivity::class.java)) }
        }
        findViewById<Button>(R.id.btnAuthors).setOnClickListener {
            startActivity(Intent(this, AuthorsActivity::class.java))
        }
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            Api.call({ Api.logout() }, {
                startActivity(Intent(this, LoginActivity::class.java)); finish()
            }, {})
        }
        list.setOnItemClickListener { _, _, pos, _ ->
            val b = books[pos]
            startActivity(Intent(this, BookEditActivity::class.java)
                .putExtra("id", b.id).putExtra("title", b.title)
                .putExtra("year", b.year).putExtra("authorId", b.authorId))
        }
    }

    // список оновлюється щоразу при поверненні на екран (після додавання/зміни/видалення)
    override fun onResume() {
        super.onResume()
        Api.call({ Api.books() }, { result ->
            books = result
            list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
                result.map { "${it.title} (${it.year})\n${it.author}" })
            status.text = "Книг у базі: ${result.size}"
        }, { status.text = it })
    }
}
