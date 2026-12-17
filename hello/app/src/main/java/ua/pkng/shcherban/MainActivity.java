package ua.pkng.shcherban;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // поля для напису і кнопки
    TextView nameText;
    Button pressButton;

    // обробник натискання на кнопку
    OnClickListener obrobka = new OnClickListener() {
        @Override
        public void onClick(View v) {
            nameText.setText("Button was pressed!");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // знаходимо елементи у вікні програми за їхніми Id
        nameText = (TextView) findViewById(R.id.textView1);
        pressButton = (Button) findViewById(R.id.button1);

        // призначаємо обробник події натискання
        pressButton.setOnClickListener(obrobka);
    }
}
