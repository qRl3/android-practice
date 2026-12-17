package ua.pkng.afv

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var textLifecycle: TextView
    private lateinit var textResult: TextView

    // Activity Result API: реєструємо обробник результату ДО запуску активності
    private val bookLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val rating = result.data?.getIntExtra(BookActivity.EXTRA_RATING, 0) ?: 0
            textResult.text = "Отримано оцінку з BookActivity: $rating ★"
        } else {
            textResult.text = "BookActivity закрито без оцінки"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        textLifecycle = findViewById(R.id.textLifecycle)
        textResult = findViewById(R.id.textResult)
        log("onCreate")

        // явний виклик: вказуємо клас активності і передаємо дані через extras
        findViewById<Button>(R.id.btnOpenBook).setOnClickListener {
            val intent = Intent(this, BookActivity::class.java).apply {
                putExtra(BookActivity.EXTRA_TITLE, "Захар Беркут")
                putExtra(BookActivity.EXTRA_AUTHOR, "Іван Франко")
                putExtra(BookActivity.EXTRA_SOURCE, "явний Intent")
            }
            bookLauncher.launch(intent)
        }

        // неявний виклик: лише дія, систему знаходить активність за IntentFilter
        findViewById<Button>(R.id.btnImplicit).setOnClickListener {
            val intent = Intent("ua.pkng.afv.SHOW_BOOK").apply {
                setPackage(packageName)
                putExtra(BookActivity.EXTRA_TITLE, "Місто")
                putExtra(BookActivity.EXTRA_AUTHOR, "Валер'ян Підмогильний")
                putExtra(BookActivity.EXTRA_SOURCE, "неявний Intent (IntentFilter)")
            }
            bookLauncher.launch(intent)
        }

        // неявний виклик стороннього застосунку
        findViewById<Button>(R.id.btnShare).setOnClickListener {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Раджу прочитати «Захар Беркут» Івана Франка")
            }
            startActivity(Intent.createChooser(send, "Поділитися книгою"))
        }

        findViewById<Button>(R.id.btnFragments).setOnClickListener {
            startActivity(Intent(this, FragmentsActivity::class.java))
        }
    }

    override fun onStart() { super.onStart(); log("onStart") }
    override fun onResume() { super.onResume(); log("onResume") }
    override fun onPause() { super.onPause(); log("onPause") }
    override fun onStop() { super.onStop(); log("onStop") }
    override fun onRestart() { super.onRestart(); log("onRestart") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy") }

    private fun log(event: String) {
        Log.d(TAG, event)
        textLifecycle.append("$event\n")
    }

    companion object { const val TAG = "Lifecycle" }
}
