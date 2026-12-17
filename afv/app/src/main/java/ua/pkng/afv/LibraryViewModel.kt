package ua.pkng.afv

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

data class Book(val title: String, val author: String, val year: Int)

// ViewModel переживає поворот екрана і спільна для активності та її фрагментів
class LibraryViewModel : ViewModel() {

    val books = listOf(
        Book("Захар Беркут", "Іван Франко", 1883),
        Book("Тіні забутих предків", "Михайло Коцюбинський", 1911),
        Book("Місто", "Валер'ян Підмогильний", 1928),
        Book("Кайдашева сім'я", "Іван Нечуй-Левицький", 1879)
    )

    private val _selected = MutableLiveData<Book>()
    val selected: LiveData<Book> = _selected

    private val _likes = MutableLiveData(0)
    val likes: LiveData<Int> = _likes

    var openedCount = 0
        private set

    fun select(book: Book) {
        _selected.value = book
        openedCount++
    }

    fun like() { _likes.value = (_likes.value ?: 0) + 1 }
}
