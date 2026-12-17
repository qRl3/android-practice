package ua.pkng.afv

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

class DetailFragment : Fragment(R.layout.fragment_detail) {

    // той самий екземпляр ViewModel, що й у активності та CatalogFragment
    private val viewModel: LibraryViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("FragmentLifecycle", "DetailFragment onViewCreated")
        val text = view.findViewById<TextView>(R.id.textDetail)
        viewModel.selected.observe(viewLifecycleOwner) { book ->
            text.text = "«${book.title}»\nАвтор: ${book.author}\nРік: ${book.year}"
        }
        view.findViewById<Button>(R.id.btnLike).setOnClickListener { viewModel.like() }
    }
}
