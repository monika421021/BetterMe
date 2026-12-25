
package com.example.betterme;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AchievementsActivity extends AppCompatActivity {

    private TextView tvAchievementSummary;
    private LinearLayout achievementsContainer;
    private Button btnBackAchievements;

    private DatabaseHelper db;
    private String userEmail;
    private boolean isDarkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievements);

        tvAchievementSummary =
                findViewById(R.id.tvAchievementSummary);
        achievementsContainer =
                findViewById(R.id.achievementsContainer);
        btnBackAchievements =
                findViewById(R.id.btnBackAchievements);

        SharedPreferences preferences =
                getSharedPreferences("BetterMeSettings", MODE_PRIVATE);

        isDarkMode = preferences.getBoolean("dark_mode", false);

        applyAchievementsTheme(findViewById(android.R.id.content));

        db = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("user_email");

        if (userEmail == null || userEmail.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Please login again.",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        showAchievements();

        btnBackAchievements.setOnClickListener(v -> finish());
    }

    private void applyAchievementsTheme(View view) {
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
                applyAchievementsTheme(group.getChildAt(i));
            }
        }

        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            textView.setTextColor(textColor);
        }

        if (view instanceof Button) {
            Button button = (Button) view;
            button.setTextColor(Color.WHITE);
            button.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            greenColor
                    )
            );
        }
    }

    private void showAchievements() {
        achievementsContainer.removeAllViews();

        int totalHabits = 0;
        int totalCompletions = 0;
        int bestStreak = 0;

        Cursor cursor = db.getHabits(userEmail);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                totalHabits++;

                int habitId = cursor.getInt(0);
                int status = cursor.getInt(3);

                if (status == 1) {
                    totalCompletions++;
                }

                int streak = db.getHabitStreak(habitId);

                if (streak > bestStreak) {
                    bestStreak = streak;
                }

                Cursor history = db.getHabitHistory(habitId);

                if (history != null) {
                    totalCompletions += Math.max(
                            0,
                            history.getCount() - (status == 1 ? 1 : 0)
                    );
                    history.close();
                }
            }

            cursor.close();
        }

        tvAchievementSummary.setText(
                "🏆 Your Achievements\n\n" +
                        "Habits created: " + totalHabits + "\n" +
                        "Recorded completions: " + totalCompletions + "\n" +
                        "Best current streak: " + bestStreak + " day(s)"
        );

        addBadge(
                "🥉 First Step",
                "Complete your first habit.",
                totalCompletions >= 1
        );

        addBadge(
                "🥈 3-Day Streak",
                "Maintain a 3-day habit streak.",
                bestStreak >= 3
        );

        addBadge(
                "🥇 7-Day Streak",
                "Maintain a 7-day habit streak.",
                bestStreak >= 7
        );

        addBadge(
                "🌟 Habit Master",
                "Record 10 habit completions.",
                totalCompletions >= 10
        );
    }

    private void addBadge(
            String title,
            String description,
            boolean unlocked
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);

        int cardColor;

        if (isDarkMode) {
            cardColor = unlocked
                    ? Color.rgb(42, 72, 56)
                    : Color.rgb(43, 48, 45);
        } else {
            cardColor = unlocked
                    ? Color.rgb(220, 239, 227)
                    : Color.rgb(235, 237, 235);
        }

        card.setBackgroundColor(cardColor);

        TextView badgeTitle = new TextView(this);
        badgeTitle.setText(
                (unlocked ? "✅ " : "🔒 ") + title
        );
        badgeTitle.setTextSize(19);
        badgeTitle.setTypeface(null, Typeface.BOLD);
        badgeTitle.setTextColor(
                isDarkMode
                        ? Color.rgb(240, 245, 241)
                        : Color.rgb(24, 60, 45)
        );

        TextView badgeDescription = new TextView(this);
        badgeDescription.setText(description);
        badgeDescription.setTextSize(15);
        badgeDescription.setTextColor(
                isDarkMode
                        ? Color.rgb(195, 207, 199)
                        : Color.rgb(80, 95, 85)
        );
        badgeDescription.setPadding(0, 8, 0, 8);

        TextView badgeStatus = new TextView(this);
        badgeStatus.setText(
                unlocked ? "UNLOCKED" : "NOT UNLOCKED YET"
        );
        badgeStatus.setTextSize(13);
        badgeStatus.setTypeface(null, Typeface.BOLD);
        badgeStatus.setTextColor(
                unlocked
                        ? (isDarkMode
                        ? Color.rgb(103, 220, 155)
                        : Color.rgb(36, 122, 84))
                        : (isDarkMode
                        ? Color.LTGRAY
                        : Color.GRAY)
        );

        card.addView(badgeTitle);
        card.addView(badgeDescription);
        card.addView(badgeStatus);

        achievementsContainer.addView(card);
    }

    @Override
    protected void onDestroy() {
        if (db != null) {
            db.close();
        }

        super.onDestroy();
    }
}
