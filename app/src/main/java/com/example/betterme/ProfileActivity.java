
package com.example.betterme;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    TextView tvProfileName, tvProfileEmail;
    TextView tvTotalHabits, tvCompletedHabits;
    Button btnProfileBack, btnProfileLogout;
    DatabaseHelper db;
    String userEmail, userName;
    boolean isDarkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvTotalHabits = findViewById(R.id.tvTotalHabits);
        tvCompletedHabits = findViewById(R.id.tvCompletedHabits);
        btnProfileBack = findViewById(R.id.btnProfileBack);
        btnProfileLogout = findViewById(R.id.btnProfileLogout);

        db = new DatabaseHelper(this);

        SharedPreferences preferences =
                getSharedPreferences("BetterMeSettings", MODE_PRIVATE);

        isDarkMode = preferences.getBoolean("dark_mode", false);

        applyProfileTheme(findViewById(android.R.id.content));

        userEmail = getIntent().getStringExtra("user_email");
        userName = getIntent().getStringExtra("user_name");

        if (userEmail == null) {
            userEmail = "";
        }

        if (userName == null || userName.isEmpty()) {
            userName = db.getUserName(userEmail);
        }

        if (userName == null || userName.isEmpty()) {
            userName = "User";
        }

        tvProfileName.setText(userName);
        tvProfileEmail.setText(userEmail);

        loadSummary();

        btnProfileBack.setOnClickListener(v -> finish());

        btnProfileLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    private void applyProfileTheme(View view) {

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
                applyProfileTheme(group.getChildAt(i));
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

    private void loadSummary() {

        Cursor cursor = db.getHabits(userEmail);

        int total = 0;
        int completed = 0;

        if (cursor != null) {
            while (cursor.moveToNext()) {
                total++;

                if (cursor.getInt(3) == 1) {
                    completed++;
                }
            }

            cursor.close();
        }

        tvTotalHabits.setText("Total Habits: " + total);
        tvCompletedHabits.setText("Completed Today: " + completed);
    }

    @Override
    protected void onDestroy() {
        if (db != null) {
            db.close();
        }

        super.onDestroy();
    }
}
