package ua.pkng.library

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** CRUD для другої таблиці — авторів. Натискання на автора вибирає його для зміни або видалення. */
class AuthorsActivity : AppCompatActivity() {
    private var authors: List<Author> = emptyList()
    private var selected: Author? = null
    private lateinit var edit: EditText
    private lateinit var save: Button
    private lateinit var delete: Button
    private lateinit var status: TextView
    private lateinit var list: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_authors)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        edit = findViewById(R.id.editAuthor)
        save = findViewById(R.id.btnSaveAuthor)
        delete = findViewById(R.id.btnDeleteAuthor)
        status = findViewById(R.id.textStatus)
        list = findViewById(R.id.listAuthors)

        list.setOnItemClickListener { _, _, pos, _ ->
            selected = authors[pos]
            edit.setText(selected!!.name)
            save.text = "Зберегти"
            delete.isEnabled = true
        }
        save.setOnClickListener {
            val name = edit.text.toString().trim()
            if (name.isEmpty()) { status.text = "Введіть ім'я автора"; return@setOnClickListener }
            val s = selected
            Api.call({ if (s == null) Api.addAuthor(name) else Api.updateAuthor(s.id, name) },
                { status.text = if (s == null) "Автора додано" else "Автора змінено"; reset(); load() },
                { status.text = it })
        }
        delete.setOnClickListener {
            val s = selected ?: return@setOnClickListener
            Api.call({ Api.deleteAuthor(s.id) }, { status.text = "Автора видалено"; reset(); load() }, { status.text = it })
        }
        load()
    }

    private fun reset() {
        selected = null; edit.setText(""); save.text = "Додати"; delete.isEnabled = false
    }

    private fun load() {
        Api.call({ Api.authors() }, { result ->
            authors = result
            list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
                result.map { "${it.name} — книг: ${it.books}" })
        }, { status.text = it })
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
