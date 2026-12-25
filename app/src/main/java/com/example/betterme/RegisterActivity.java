
package com.example.betterme;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etName, etRegEmail;
    EditText etRegPassword, etConfirmPassword;
    Button btnRegister;
    TextView tvGoToLogin;
    DatabaseHelper databaseHelper;

    boolean isDarkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        databaseHelper = new DatabaseHelper(this);

        SharedPreferences preferences =
                getSharedPreferences("BetterMeSettings", MODE_PRIVATE);

        isDarkMode = preferences.getBoolean("dark_mode", false);

        applyRegisterTheme(findViewById(android.R.id.content));

        btnRegister.setOnClickListener(v -> registerUser());

        tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
            finish();
        });
    }

    private void applyRegisterTheme(View view) {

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
                applyRegisterTheme(group.getChildAt(i));
            }
        }

        if (view instanceof EditText) {
            EditText editText = (EditText) view;

            editText.setTextColor(text);
            editText.setHintTextColor(
                    isDarkMode ? Color.LTGRAY : Color.GRAY
            );

            editText.setBackgroundTintList(
                    ColorStateList.valueOf(green)
            );

        } else if (view instanceof TextView) {
            TextView textView = (TextView) view;
            textView.setTextColor(text);
        }

        if (view instanceof Button) {
            Button button = (Button) view;

            button.setBackgroundTintList(
                    ColorStateList.valueOf(green)
            );

            button.setTextColor(Color.WHITE);
        }
    }

    private void registerUser() {

        String name = etName.getText().toString().trim();
        String email = etRegEmail.getText().toString().trim();
        String password = etRegPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        if (name.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirm.isEmpty()) {
            showMessage("Please fill all fields");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showMessage("Enter a valid email");
            return;
        }

        if (password.length() < 6) {
            showMessage("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirm)) {
            showMessage("Passwords do not match");
            return;
        }

        boolean success =
                databaseHelper.registerUser(name, email, password);

        if (success) {

            showMessage("Account created successfully!");

            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            );

            intent.putExtra("registered_email", email);
            startActivity(intent);
            finish();

        } else {
            showMessage("Email already registered or database error");
        }
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }
}
