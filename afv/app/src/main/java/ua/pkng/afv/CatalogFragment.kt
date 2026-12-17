package ua.pkng.afv

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

class CatalogFragment : Fragment(R.layout.fragment_catalog) {

    private val viewModel: LibraryViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("FragmentLifecycle", "CatalogFragment onViewCreated")
        val root = view.findViewById<LinearLayout>(R.id.catalogRoot)
        viewModel.books.forEachIndexed { i, book ->
            root.addView(Button(requireContext()).apply {
                text = "${book.title} — ${book.author}"
                tag = "book$i"
                setOnClickListener {
                    viewModel.select(book)
                    (requireActivity() as FragmentsActivity).openDetail()
                }
            })
        }
    }

    override fun onDestroyView() {
        Log.d("FragmentLifecycle", "CatalogFragment onDestroyView")
        super.onDestroyView()
    }
}
