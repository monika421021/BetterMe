
package com.example.betterme;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private TextView tvSelectedDate, tvCompletedCount;
    private Button btnBack;

    private DatabaseHelper db;
    private String userEmail;
    private boolean isDarkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        SharedPreferences preferences =
                getSharedPreferences("BetterMeSettings", MODE_PRIVATE);

        isDarkMode = preferences.getBoolean("dark_mode", false);

        calendarView = findViewById(R.id.calendarView);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        btnBack = findViewById(R.id.btnBack);

        applyCalendarTheme(findViewById(android.R.id.content));

        db = new DatabaseHelper(this);

        userEmail = getIntent().getStringExtra("user_email");

        if (userEmail == null) {
            userEmail = "";
        }

        calendarView.setOnDateChangeListener(
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);

                    updateCalendarData(selected);
                }
        );

        Calendar today = Calendar.getInstance();
        updateCalendarData(today);

        btnBack.setOnClickListener(v -> finish());
    }

    private void applyCalendarTheme(View view) {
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
                applyCalendarTheme(group.getChildAt(i));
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

        if (view instanceof CalendarView) {
            CalendarView calendar = (CalendarView) view;
            calendar.setBackgroundColor(backgroundColor);
            calendar.setDateTextAppearance(
                    isDarkMode
                            ? android.R.style.TextAppearance_Material_Body1
                            : android.R.style.TextAppearance_Material_Body1
            );
            calendar.setWeekDayTextAppearance(
                    android.R.style.TextAppearance_Material_Body1
            );
            calendar.setFocusedMonthDateColor(textColor);
            calendar.setUnfocusedMonthDateColor(
                    isDarkMode
                            ? Color.rgb(130, 145, 135)
                            : Color.rgb(150, 160, 150)
            );
            calendar.setSelectedWeekBackgroundColor(
                    isDarkMode
                            ? Color.rgb(42, 72, 56)
                            : Color.rgb(220, 239, 227)
            );
        }
    }

    private void updateCalendarData(Calendar calendar) {
        SimpleDateFormat databaseFormat =
                new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);

        SimpleDateFormat displayFormat =
                new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

        String date = databaseFormat.format(calendar.getTime());
        String displayDate = displayFormat.format(calendar.getTime());

        tvSelectedDate.setText("Selected Date: " + displayDate);

        int completed = db.getCompletedHabitsForDate(date, userEmail);

        tvCompletedCount.setText(
                "Completed Habits: " + completed
        );
    }

    @Override
    protected void onDestroy() {
        if (db != null) {
            db.close();
        }

        super.onDestroy();
    }
}
