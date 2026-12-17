package ua.pkng.afv

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class BookActivity : AppCompatActivity() {

    private var backPressedOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book)

        // отримуємо дані, передані з першої активності
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "—"
        val author = intent.getStringExtra(EXTRA_AUTHOR) ?: "—"
        findViewById<TextView>(R.id.textBook).text = "«$title»\n$author"
        findViewById<TextView>(R.id.textSource).text = "Відкрито через: ${intent.getStringExtra(EXTRA_SOURCE)}"

        findViewById<Button>(R.id.btnRate5).setOnClickListener { returnRating(5) }
        findViewById<Button>(R.id.btnRate3).setOnClickListener { returnRating(3) }

        // кастомна логіка кнопки «Назад»: вийти лише після другого натискання
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (backPressedOnce) {
                    setResult(RESULT_CANCELED)
                    finish()
                } else {
                    backPressedOnce = true
                    Toast.makeText(this@BookActivity, "Натисніть «Назад» ще раз, щоб вийти без оцінки", Toast.LENGTH_LONG).show()
                }
            }
        })
    }

    private fun returnRating(rating: Int) {
        setResult(RESULT_OK, Intent().putExtra(EXTRA_RATING, rating))
        finish()
    }

    companion object {
        const val EXTRA_TITLE = "title"
        const val EXTRA_AUTHOR = "author"
        const val EXTRA_SOURCE = "source"
        const val EXTRA_RATING = "rating"
    }
}
