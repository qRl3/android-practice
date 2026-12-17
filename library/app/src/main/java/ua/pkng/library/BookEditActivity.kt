package ua.pkng.library

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Додавання нової книги або зміна/видалення наявної (якщо передано id). */
class BookEditActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_edit)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val id = intent.getIntExtra("id", 0)
        val title = findViewById<EditText>(R.id.editTitle)
        val year = findViewById<EditText>(R.id.editYear)
        val spinner = findViewById<Spinner>(R.id.spinnerAuthor)
        val error = findViewById<TextView>(R.id.textError)
        val delete = findViewById<Button>(R.id.btnDelete)
        var authors: List<Author> = emptyList()

        if (id != 0) {
            setTitle("Редагування книги")
            title.setText(intent.getStringExtra("title"))
            year.setText(intent.getIntExtra("year", 0).toString())
            delete.visibility = View.VISIBLE
        } else setTitle("Нова книга")

        Api.call({ Api.authors() }, { list ->
            authors = list
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
            val idx = list.indexOfFirst { it.id == intent.getIntExtra("authorId", -1) }
            if (idx >= 0) spinner.setSelection(idx)
        }, { error.text = it })

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val y = year.text.toString().toIntOrNull()
            if (title.text.isBlank() || y == null || authors.isEmpty()) {
                error.text = "Заповніть назву, рік і оберіть автора"; return@setOnClickListener
            }
            val book = Book(id, title.text.toString().trim(), y, authors[spinner.selectedItemPosition].id)
            Api.call({ if (id == 0) Api.addBook(book) else Api.updateBook(book) }, { finish() }, { error.text = it })
        }
        delete.setOnClickListener {
            Api.call({ Api.deleteBook(id) }, { finish() }, { error.text = it })
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
