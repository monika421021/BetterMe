
package com.example.betterme;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    TextView tvWelcome, tvHabitsList, tvProgress;
    Button btnAddHabit, btnLogout, btnProfile, btnCalendar;
    Button btnGoals, btnAchievements, btnStatistics, btnTheme;
    LinearLayout habitsContainer, weeklyContainer;
    DatabaseHelper db;
    String userEmail, userName;
    boolean isDarkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvHabitsList = findViewById(R.id.tvHabitsList);
        tvProgress = findViewById(R.id.tvProgress);

        btnAddHabit = findViewById(R.id.btnAddHabit);
        btnLogout = findViewById(R.id.btnLogout);
        btnProfile = findViewById(R.id.btnProfile);
        btnCalendar = findViewById(R.id.btnCalendar);
        btnGoals = findViewById(R.id.btnGoals);
        btnAchievements = findViewById(R.id.btnAchievements);
        btnStatistics = findViewById(R.id.btnStatistics);
        btnTheme = findViewById(R.id.btnTheme);

        habitsContainer = findViewById(R.id.habitsContainer);
        weeklyContainer = findViewById(R.id.weeklyContainer);

        db = new DatabaseHelper(this);

        SharedPreferences preferences =
                getSharedPreferences("BetterMeSettings", MODE_PRIVATE);

        isDarkMode = preferences.getBoolean("dark_mode", false);

        userEmail = getIntent().getStringExtra("user_email");
        userName = getIntent().getStringExtra("user_name");

        if (userEmail == null) userEmail = "";
        if (userName == null) userName = "";

        tvWelcome.setText(
                "Hello, " + (userName.isEmpty() ? "there" : userName) + "!"
        );

        btnAddHabit.setOnClickListener(v -> {
            Intent i = new Intent(this, AddHabitActivity.class);
            i.putExtra("user_email", userEmail);
            startActivity(i);
        });

        btnGoals.setOnClickListener(v -> {
            Intent i = new Intent(this, GoalsActivity.class);
            i.putExtra("user_email", userEmail);
            startActivity(i);
        });

        btnAchievements.setOnClickListener(v -> {
            Intent i = new Intent(this, AchievementsActivity.class);
            i.putExtra("user_email", userEmail);
            startActivity(i);
        });

        btnStatistics.setOnClickListener(v -> {
            Intent i = new Intent(this, StatisticsActivity.class);
            i.putExtra("user_email", userEmail);
            startActivity(i);
        });

        btnProfile.setOnClickListener(v -> {
            Intent i = new Intent(this, ProfileActivity.class);
            i.putExtra("user_email", userEmail);
            i.putExtra("user_name", userName);
            startActivity(i);
        });

        btnCalendar.setOnClickListener(v -> {
            Intent i = new Intent(this, CalendarActivity.class);
            i.putExtra("user_email", userEmail);
            startActivity(i);
        });

        btnLogout.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );
            startActivity(i);
            finish();
        });

        btnTheme.setOnClickListener(v -> {
            isDarkMode = !isDarkMode;

            preferences.edit()
                    .putBoolean("dark_mode", isDarkMode)
                    .apply();

            applyTheme();
            loadHabits();
            loadWeeklyProgress();

            Toast.makeText(
                    this,
                    isDarkMode ? "Dark Mode enabled" : "Light Mode enabled",
                    Toast.LENGTH_SHORT
            ).show();
        });

        applyTheme();
    }

    private int backgroundColor() {
        return isDarkMode
                ? Color.rgb(25, 32, 29)
                : Color.rgb(244, 247, 245);
    }

    private int cardColor() {
        return isDarkMode
                ? Color.rgb(43, 52, 47)
                : Color.WHITE;
    }

    private int textColor() {
        return isDarkMode
                ? Color.rgb(240, 245, 241)
                : Color.rgb(24, 60, 45);
    }

    private int mutedColor() {
        return isDarkMode
                ? Color.rgb(190, 202, 194)
                : Color.rgb(101, 117, 107);
    }

    private int accentColor() {
        return isDarkMode
                ? Color.rgb(103, 196, 145)
                : Color.rgb(36, 122, 84);
    }

    private int paleColor() {
        return isDarkMode
                ? Color.rgb(53, 67, 59)
                : Color.rgb(220, 239, 227);
    }

    private void applyTheme() {
        ScrollView root = findViewById(R.id.dashboardRoot);

        if (root != null) {
            root.setBackgroundColor(backgroundColor());

            if (root.getChildAt(0) instanceof ViewGroup) {
                applyTextColors((ViewGroup) root.getChildAt(0));
            }
        }

        tvWelcome.setTextColor(textColor());

        tvProgress.setBackgroundColor(
                isDarkMode
                        ? Color.rgb(43, 72, 56)
                        : Color.rgb(220, 239, 227)
        );
        tvProgress.setTextColor(accentColor());

        tvHabitsList.setBackgroundColor(cardColor());
        tvHabitsList.setTextColor(textColor());

        weeklyContainer.setBackgroundColor(cardColor());

        btnTheme.setText(
                isDarkMode
                        ? "☀️ Switch to Light Mode"
                        : "🌙 Switch to Dark Mode"
        );

        // All five navigation buttons use the same light green style.
        ColorStateList paleTint =
                ColorStateList.valueOf(paleColor());

        btnAddHabit.setBackgroundTintList(paleTint);
        btnGoals.setBackgroundTintList(paleTint);
        btnAchievements.setBackgroundTintList(paleTint);
        btnStatistics.setBackgroundTintList(paleTint);
        btnProfile.setBackgroundTintList(paleTint);
        btnCalendar.setBackgroundTintList(paleTint);

        btnAddHabit.setTextColor(textColor());
        btnGoals.setTextColor(textColor());
        btnAchievements.setTextColor(textColor());
        btnStatistics.setTextColor(textColor());
        btnProfile.setTextColor(textColor());
        btnCalendar.setTextColor(textColor());

        btnTheme.setBackgroundTintList(paleTint);
        btnTheme.setTextColor(textColor());

        btnLogout.setBackgroundTintList(
                ColorStateList.valueOf(
                        isDarkMode
                                ? Color.rgb(95, 52, 52)
                                : Color.rgb(235, 225, 225)
                )
        );
        btnLogout.setTextColor(textColor());
    }

    private void applyTextColors(View view) {
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(textColor());
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                applyTextColors(group.getChildAt(i));
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null && userEmail != null) {
            loadHabits();
            loadWeeklyProgress();
        }
    }

    private void loadHabits() {
        habitsContainer.removeAllViews();

        Cursor c = db.getHabits(userEmail);
        int total = 0;
        int completed = 0;

        if (c == null) return;

        while (c.moveToNext()) {
            total++;

            int id = c.getInt(0);
            String name = c.getString(1);
            String category = c.getString(2);
            int status = c.getInt(3);

            if (status == 1) completed++;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(24, 16, 24, 16);
            card.setBackgroundColor(cardColor());

            LinearLayout.LayoutParams cp =
                    new LinearLayout.LayoutParams(-1, -2);
            cp.setMargins(0, 0, 0, 16);
            card.setLayoutParams(cp);

            CheckBox check = new CheckBox(this);
            check.setText(name);
            check.setTextSize(18);
            check.setTextColor(textColor());
            check.setButtonTintList(
                    ColorStateList.valueOf(accentColor())
            );
            check.setChecked(status == 1);
            card.addView(check);

            TextView categoryView = new TextView(this);
            categoryView.setText("Category: " + category);
            categoryView.setTextColor(mutedColor());
            card.addView(categoryView);

            TextView streakView = new TextView(this);
            streakView.setText(
                    "🔥 Current streak: " +
                            db.getHabitStreak(id) + " day(s)"
            );
            streakView.setTextColor(accentColor());
            streakView.setTextSize(16);
            streakView.setPadding(0, 8, 0, 8);
            card.addView(streakView);

            check.setOnCheckedChangeListener((button, checked) -> {
                db.updateHabitStatus(id, checked ? 1 : 0);
                loadHabits();
                loadWeeklyProgress();
            });

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);

            Button historyButton = new Button(this);
            historyButton.setText("History");
            actions.addView(historyButton);

            Button editButton = new Button(this);
            editButton.setText("Edit");
            actions.addView(editButton);

            Button deleteButton = new Button(this);
            deleteButton.setText("Delete");
            actions.addView(deleteButton);

            styleSmallButton(historyButton);
            styleSmallButton(editButton);
            styleSmallButton(deleteButton);

            card.addView(actions);
            habitsContainer.addView(card);

            historyButton.setOnClickListener(
                    v -> showHistory(id, name)
            );

            editButton.setOnClickListener(
                    v -> showEditDialog(id, name, category)
            );

            deleteButton.setOnClickListener(v ->
                    new AlertDialog.Builder(this)
                            .setTitle("Delete Habit")
                            .setMessage("Delete " + name + "?")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Delete", (dialog, which) -> {
                                db.deleteHabit(id);
                                loadHabits();
                                loadWeeklyProgress();

                                Toast.makeText(
                                        this,
                                        "Habit deleted",
                                        Toast.LENGTH_SHORT
                                ).show();
                            })
                            .show()
            );
        }

        c.close();

        tvHabitsList.setVisibility(
                total == 0 ? View.VISIBLE : View.GONE
        );

        if (total == 0) {
            tvHabitsList.setText(
                    "No habits added yet. Tap Add New Habit!"
            );
        }

        int percent = total == 0 ? 0 : completed * 100 / total;

        tvProgress.setText(
                completed + " of " + total +
                        " habits completed (" + percent + "%)"
        );

        applyTheme();
    }

    private void styleSmallButton(Button button) {
        button.setTextColor(textColor());
        button.setBackgroundTintList(
                ColorStateList.valueOf(paleColor())
        );
    }

    private void loadWeeklyProgress() {
        weeklyContainer.removeAllViews();

        Calendar calendar = Calendar.getInstance();

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);

        SimpleDateFormat dayFormat =
                new SimpleDateFormat("EEE", Locale.getDefault());

        int[] counts = new int[7];
        String[] days = new String[7];
        int maxCount = 1;

        for (int i = 0; i < 7; i++) {
            calendar.setTimeInMillis(System.currentTimeMillis());
            calendar.add(Calendar.DAY_OF_YEAR, i - 6);

            String date = dateFormat.format(calendar.getTime());
            days[i] = dayFormat.format(calendar.getTime());
            counts[i] = db.getCompletedHabitsForDate(date, userEmail);

            if (counts[i] > maxCount) {
                maxCount = counts[i];
            }
        }

        TextView heading = new TextView(this);
        heading.setText("Last 7 Days 📅");
        heading.setTextSize(20);
        heading.setTextColor(textColor());
        heading.setPadding(0, 8, 0, 12);
        weeklyContainer.addView(heading);

        for (int i = 0; i < 7; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);

            TextView day = new TextView(this);
            day.setText(days[i]);
            day.setTextColor(textColor());
            day.setWidth(55);
            row.addView(day);

            LinearLayout track = new LinearLayout(this);
            track.setBackgroundColor(
                    isDarkMode
                            ? Color.rgb(61, 72, 64)
                            : Color.rgb(225, 235, 228)
            );
            track.setLayoutParams(
                    new LinearLayout.LayoutParams(0, 24, 1)
            );

            View bar = new View(this);
            bar.setBackgroundColor(accentColor());

            int width = counts[i] * 100 / maxCount;

            track.addView(
                    bar,
                    new LinearLayout.LayoutParams(
                            0,
                            -1,
                            Math.max(width, counts[i] > 0 ? 1 : 0)
                    )
            );

            row.addView(track);

            TextView count = new TextView(this);
            count.setText("  " + counts[i]);
            count.setTextColor(textColor());
            row.addView(count);

            weeklyContainer.addView(
                    row,
                    new LinearLayout.LayoutParams(-1, 48)
            );
        }
    }

    private void showHistory(int id, String name) {
        Cursor c = db.getHabitHistory(id);
        StringBuilder text = new StringBuilder();

        if (c != null) {
            while (c.moveToNext()) {
                text.append("✅ ")
                        .append(c.getString(0))
                        .append("\n");
            }
            c.close();
        }

        if (text.length() == 0) {
            text.append("No completion history yet.");
        }

        new AlertDialog.Builder(this)
                .setTitle(name + " - History")
                .setMessage(text.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void showEditDialog(
            int id,
            String oldName,
            String oldCategory
    ) {
        android.widget.EditText input =
                new android.widget.EditText(this);

        input.setText(oldName);
        input.setHint("Habit name");

        String[] categories = {
                "Health", "Fitness", "Study",
                "Personal Growth", "Other"
        };

        android.widget.Spinner spinner =
                new android.widget.Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);

        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(oldCategory)) {
                spinner.setSelection(i);
                break;
            }
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 8, 32, 8);
        layout.addView(input);
        layout.addView(spinner);

        new AlertDialog.Builder(this)
                .setTitle("Edit Habit")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName =
                            input.getText().toString().trim();

                    if (newName.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Enter habit name",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    db.updateHabit(
                            id,
                            newName,
                            spinner.getSelectedItem().toString()
                    );

                    loadHabits();
                    loadWeeklyProgress();

                    Toast.makeText(
                            this,
                            "Habit updated",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        if (db != null) {
            db.close();
        }
        super.onDestroy();
    }
}
