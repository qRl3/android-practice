package ua.pkng.library

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        val login = findViewById<EditText>(R.id.editLogin)
        val password = findViewById<EditText>(R.id.editPassword)
        val error = findViewById<TextView>(R.id.textError)
        val btn = findViewById<Button>(R.id.btnLogin)

        btn.setOnClickListener {
            if (login.text.isBlank() || password.text.isBlank()) {
                error.text = "Введіть логін і пароль"; return@setOnClickListener
            }
            btn.isEnabled = false
            Api.call({ Api.doLogin(login.text.toString().trim(), password.text.toString()) }, {
                startActivity(Intent(this, BooksActivity::class.java))
                finish()
            }, { msg ->
                error.text = msg
                btn.isEnabled = true
            })
        }
    }
}
