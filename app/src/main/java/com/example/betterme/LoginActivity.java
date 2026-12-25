
package com.example.betterme;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;
    DatabaseHelper databaseHelper;
    boolean isDarkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        databaseHelper = new DatabaseHelper(this);

        SharedPreferences preferences =
                getSharedPreferences("BetterMeSettings", MODE_PRIVATE);

        isDarkMode = preferences.getBoolean("dark_mode", false);

        applyLoginTheme(findViewById(android.R.id.content));

        String registeredEmail =
                getIntent().getStringExtra("registered_email");

        if (registeredEmail != null) {
            etEmail.setText(registeredEmail);
        }

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                        "Please enter email and password",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (databaseHelper.checkUser(email, password)) {

                String name = databaseHelper.getUserName(email);

                Intent intent = new Intent(
                        LoginActivity.this,
                        DashboardActivity.class
                );

                intent.putExtra("user_name", name);
                intent.putExtra("user_email", email);

                startActivity(intent);
                finish();

            } else {
                Toast.makeText(this,
                        "Invalid email or password",
                        Toast.LENGTH_SHORT).show();
            }
        });

        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });
    }

    private void applyLoginTheme(View view) {
        int background = isDarkMode
                ? Color.rgb(25, 32, 29)
                : Color.rgb(244, 247, 245);

        int text = isDarkMode
                ? Color.rgb(240, 245, 241)
                : Color.rgb(24, 60, 45);

        int green = isDarkMode
                ? Color.rgb(103, 196, 145)
                : Color.rgb(36, 122, 84);

        if (view instanceof ViewGroup) {
            view.setBackgroundColor(background);

            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyLoginTheme(group.getChildAt(i));
            }
        }

        if (view instanceof EditText) {
            EditText editText = (EditText) view;
            editText.setTextColor(text);
            editText.setHintTextColor(isDarkMode
                    ? Color.LTGRAY : Color.GRAY);
            editText.setBackgroundTintList(
                    ColorStateList.valueOf(green));
        } else if (view instanceof TextView) {
            TextView textView = (TextView) view;
            textView.setTextColor(text);
        }

        if (view instanceof Button) {
            Button button = (Button) view;
            button.setBackgroundTintList(
                    ColorStateList.valueOf(green));
            button.setTextColor(Color.WHITE);
        }
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }
}
