package ua.pkng.afv

import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

class FragmentsActivity : AppCompatActivity() {

    private val viewModel: LibraryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fragments)

        val counter = findViewById<TextView>(R.id.textCounter)
        viewModel.likes.observe(this) { likes ->
            counter.text = "ViewModel: відкрито книг ${viewModel.openedCount}, вподобань $likes"
        }
        viewModel.selected.observe(this) {
            counter.text = "ViewModel: відкрито книг ${viewModel.openedCount}, вподобань ${viewModel.likes.value}"
        }

        // фрагмент додаємо лише при першому створенні, після повороту його відновить FragmentManager
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, CatalogFragment())
                .commit()
        }
    }

    fun openDetail() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, DetailFragment())
            .addToBackStack("detail")      // «Назад» повертає до каталогу
            .commit()
    }
}
