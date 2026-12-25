
package com.example.betterme;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvStatsMonth, tvStatsTotalHabits;
    private TextView tvStatsCompleted, tvStatsPercentage, tvStatsMessage;
    private ProgressBar progressMonthlyStats;
    private Button btnBackStatistics;

    private DatabaseHelper db;
    private String userEmail;
    private boolean isDarkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        SharedPreferences preferences =
                getSharedPreferences("BetterMeSettings", MODE_PRIVATE);

        isDarkMode = preferences.getBoolean("dark_mode", false);

        tvStatsMonth = findViewById(R.id.tvStatsMonth);
        tvStatsTotalHabits = findViewById(R.id.tvStatsTotalHabits);
        tvStatsCompleted = findViewById(R.id.tvStatsCompleted);
        tvStatsPercentage = findViewById(R.id.tvStatsPercentage);
        tvStatsMessage = findViewById(R.id.tvStatsMessage);
        progressMonthlyStats = findViewById(R.id.progressMonthlyStats);
        btnBackStatistics = findViewById(R.id.btnBackStatistics);

        applyStatisticsTheme(findViewById(android.R.id.content));

        db = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("user_email");

        btnBackStatistics.setOnClickListener(v -> finish());

        loadStatistics();
    }

    private void applyStatisticsTheme(View view) {
        int backgroundColor = isDarkMode
                ? Color.rgb(25, 32, 29)
                : Color.rgb(244, 247, 245);

        int textColor = isDarkMode
                ? Color.rgb(240, 245, 241)
                : Color.rgb(24, 60, 45);

        int greenColor = isDarkMode
                ? Color.rgb(103, 196, 145)
                : Color.rgb(36, 122, 84);

        if (view instanceof ViewGroup) {
            view.setBackgroundColor(backgroundColor);

            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                applyStatisticsTheme(group.getChildAt(i));
            }
        }

        if (view instanceof TextView) {
            ((TextView) view).setTextColor(textColor);
        }

        if (view instanceof Button) {
            Button button = (Button) view;
            button.setTextColor(Color.WHITE);
            button.setBackgroundTintList(
                    ColorStateList.valueOf(greenColor)
            );
        }

        if (view instanceof ProgressBar) {
            ProgressBar progressBar = (ProgressBar) view;
            progressBar.setProgressTintList(
                    ColorStateList.valueOf(greenColor)
            );
        }
    }

    private void loadStatistics() {
        Calendar calendar = Calendar.getInstance();

        SimpleDateFormat monthFormat =
                new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("yyyy-MM", Locale.ROOT);

        String currentMonth = dateFormat.format(calendar.getTime());

        tvStatsMonth.setText(monthFormat.format(calendar.getTime()));

        if (userEmail == null || userEmail.trim().isEmpty()) {
            showError("User session not found. Please log in again.");
            return;
        }

        int totalHabits = 0;
        int completedThisMonth = 0;
        Cursor habitsCursor = null;

        try {
            habitsCursor = db.getHabits(userEmail);

            if (habitsCursor != null) {
                totalHabits = habitsCursor.getCount();

                if (habitsCursor.moveToFirst()) {
                    do {
                        int habitId = habitsCursor.getInt(
                                habitsCursor.getColumnIndexOrThrow("id")
                        );

                        Cursor historyCursor = null;

                        try {
                            historyCursor = db.getHabitHistory(habitId);

                            if (historyCursor != null
                                    && historyCursor.moveToFirst()) {
                                do {
                                    String completionDate =
                                            historyCursor.getString(
                                                    historyCursor
                                                            .getColumnIndexOrThrow(
                                                                    "completion_date"
                                                            )
                                            );

                                    if (completionDate != null
                                            && completionDate.startsWith(
                                            currentMonth)) {
                                        completedThisMonth++;
                                    }

                                } while (historyCursor.moveToNext());
                            }
                        } finally {
                            if (historyCursor != null) {
                                historyCursor.close();
                            }
                        }

                    } while (habitsCursor.moveToNext());
                }
            }

        } catch (Exception e) {
            android.util.Log.e(
                    "BetterMeStatistics",
                    "Statistics loading failed",
                    e
            );

            showError("Unable to load statistics. Please try again.");
            return;

        } finally {
            if (habitsCursor != null) {
                habitsCursor.close();
            }
        }

        int possibleCompletions =
                totalHabits * calendar.get(Calendar.DAY_OF_MONTH);

        int percentage = possibleCompletions == 0
                ? 0
                : Math.min(
                100,
                completedThisMonth * 100 / possibleCompletions
        );

        tvStatsTotalHabits.setText("Total Habits: " + totalHabits);

        tvStatsCompleted.setText(
                "Completions This Month: " + completedThisMonth
        );

        tvStatsPercentage.setText(
                "Monthly Progress: " + percentage + "%"
        );

        progressMonthlyStats.setMax(100);
        progressMonthlyStats.setProgress(percentage);

        if (percentage >= 80) {
            tvStatsMessage.setText(
                    "Amazing work! Keep it up! 🏆"
            );
        } else if (percentage >= 50) {
            tvStatsMessage.setText(
                    "Great progress! Keep going! 🌟"
            );
        } else {
            tvStatsMessage.setText(
                    "Every small step counts! 🌱"
            );
        }
    }

    private void showError(String message) {
        tvStatsTotalHabits.setText("Total Habits: --");
        tvStatsCompleted.setText("Completions This Month: --");
        tvStatsPercentage.setText("Monthly Progress: --");
        progressMonthlyStats.setProgress(0);
        tvStatsMessage.setText(message);
    }

    @Override
    protected void onDestroy() {
        if (db != null) {
            db.close();
        }

        super.onDestroy();
    }
}
