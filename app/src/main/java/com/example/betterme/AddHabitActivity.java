
package com.example.betterme;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Calendar;
import java.util.Locale;

public class AddHabitActivity extends AppCompatActivity {

    EditText etHabitName;
    Spinner spCategory;
    Button btnSaveHabit, btnCancel, btnReminderTime;
    TextView tvReminderTime;

    DatabaseHelper db;
    String userEmail;
    String reminderTime = null;
    boolean isDarkMode;

    String[] categories = {
            "Health",
            "Study",
            "Fitness",
            "Personal Growth",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        etHabitName = findViewById(R.id.etHabitName);
        spCategory = findViewById(R.id.spCategory);
        btnSaveHabit = findViewById(R.id.btnSaveHabit);
        btnCancel = findViewById(R.id.btnCancel);
        btnReminderTime = findViewById(R.id.btnReminderTime);
        tvReminderTime = findViewById(R.id.tvReminderTime);

        db = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("user_email");

        SharedPreferences preferences =
                getSharedPreferences("BetterMeSettings", MODE_PRIVATE);

        isDarkMode = preferences.getBoolean("dark_mode", false);

        applyAddHabitTheme(findViewById(android.R.id.content));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategory.setAdapter(adapter);

        btnReminderTime.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();

            TimePickerDialog picker = new TimePickerDialog(
                    AddHabitActivity.this,
                    (view, hour, minute) -> {
                        reminderTime = String.format(
                                Locale.ROOT,
                                "%02d:%02d",
                                hour,
                                minute
                        );

                        tvReminderTime.setText(
                                "Reminder time: " +
                                        String.format(
                                                Locale.getDefault(),
                                                "%02d:%02d",
                                                hour,
                                                minute
                                        )
                        );
                    },
                    now.get(Calendar.HOUR_OF_DAY),
                    now.get(Calendar.MINUTE),
                    false
            );

            picker.setTitle("Select Daily Reminder Time");
            picker.show();
        });

        btnSaveHabit.setOnClickListener(v -> saveHabit());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void applyAddHabitTheme(View view) {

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
                applyAddHabitTheme(group.getChildAt(i));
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

        if (view instanceof Spinner) {
            view.setBackgroundTintList(
                    ColorStateList.valueOf(green)
            );
        }
    }

    private void saveHabit() {

        String name = etHabitName.getText().toString().trim();

        if (name.isEmpty()) {
            etHabitName.setError("Enter habit name");
            etHabitName.requestFocus();
            return;
        }

        if (userEmail == null || userEmail.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Please login again",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String category = spCategory.getSelectedItem().toString();

        long habitId = db.addHabitAndGetId(
                userEmail.trim(),
                name,
                category,
                reminderTime
        );

        if (habitId == -1) {
            Toast.makeText(
                    this,
                    "Unable to add habit",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (reminderTime != null) {

            if (Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.POST_NOTIFICATIONS
                        },
                        101
                );
            }

            ReminderScheduler.schedule(
                    this,
                    (int) habitId,
                    name,
                    reminderTime
            );

            Toast.makeText(
                    this,
                    "Habit saved! Daily reminder scheduled.",
                    Toast.LENGTH_LONG
            ).show();

        } else {
            Toast.makeText(
                    this,
                    "Habit added successfully!",
                    Toast.LENGTH_SHORT
            ).show();
        }

        finish();
    }

    @Override
    protected void onDestroy() {
        if (db != null) {
            db.close();
        }
        super.onDestroy();
    }
}
